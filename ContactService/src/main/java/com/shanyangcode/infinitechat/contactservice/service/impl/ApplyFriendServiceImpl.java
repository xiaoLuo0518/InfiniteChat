package com.shanyangcode.infinitechat.contactservice.service.impl;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shanyangcode.infinitechat.contactservice.constants.ConfigEnum;
import com.shanyangcode.infinitechat.contactservice.constants.FriendApplicationStatus;
import com.shanyangcode.infinitechat.contactservice.constants.FriendRequestConstants;
import com.shanyangcode.infinitechat.contactservice.data.addFriend.AddFriendRequest;
import com.shanyangcode.infinitechat.contactservice.data.addFriend.AddFriendResponse;
import com.shanyangcode.infinitechat.contactservice.data.addFriend.FriendApplicationNotification;
import com.shanyangcode.infinitechat.contactservice.data.getApply.ApplyFriendVO;
import com.shanyangcode.infinitechat.contactservice.data.getApply.ApplyListRequest;
import com.shanyangcode.infinitechat.contactservice.data.getApply.ApplyListResponse;
import com.shanyangcode.infinitechat.contactservice.data.modifyApply.ModifyApplyRequest;
import com.shanyangcode.infinitechat.contactservice.data.modifyApply.ModifyApplyResponse;
import com.shanyangcode.infinitechat.contactservice.exception.DatabaseException;
import com.shanyangcode.infinitechat.contactservice.exception.ServiceException;
import com.shanyangcode.infinitechat.contactservice.exception.UserException;
import com.shanyangcode.infinitechat.contactservice.mapper.ApplyFriendMapper;
import com.shanyangcode.infinitechat.contactservice.mapper.UserMapper;
import com.shanyangcode.infinitechat.contactservice.model.ApplyFriend;
import com.shanyangcode.infinitechat.contactservice.model.Friend;
import com.shanyangcode.infinitechat.contactservice.model.User;
import com.shanyangcode.infinitechat.contactservice.service.ApplyFriendService;
import com.shanyangcode.infinitechat.contactservice.service.FriendService;
import com.shanyangcode.infinitechat.contactservice.service.PushService;
import com.shanyangcode.infinitechat.contactservice.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;

import static com.shanyangcode.infinitechat.contactservice.constants.FriendApplicationStatus.*;

/**
 * @ClassName ApplyFriendServiceImpl
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/10 18:22
 */
@Service
@Slf4j
public class ApplyFriendServiceImpl extends ServiceImpl<ApplyFriendMapper, ApplyFriend> implements ApplyFriendService {
    @Autowired
    private UserService userService;

    @Autowired
    private ApplyFriendMapper applyFriendMapper;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private PushService pushService;

    private final Snowflake snowflake;

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private FriendService friendService;

    public ApplyFriendServiceImpl() {
        this.snowflake = IdUtil.getSnowflake(
                Integer.parseInt(ConfigEnum.WORKED_ID.getValue()),
                Integer.parseInt(ConfigEnum.DATACENTER_ID.getValue())
        );
    }

    @Override
    public AddFriendResponse addFriend(String userUuid, String receiveUserUuid, AddFriendRequest request) throws Exception {
        Long senderId = Long.valueOf(userUuid);
        Long receiverId = Long.valueOf(receiveUserUuid);
        String msg = request.getMsg();

        User senderUser = getUserById(senderId);
        User receiveuser = getUserById(receiverId);

        FriendApplicationNotification notification = createNotification(senderUser);
        //查询是否已经存在好友申请
        ApplyFriend applyFriend = findExistingApplyFriend(senderId, receiverId);
        if (applyFriend == null) {
            return handleNewFriendApplication(senderId, receiverId, msg, notification);
        }
        return new AddFriendResponse().setMessage("已经发送过啦 等等吧");
    }

    //获取好友申请列表
    @Override
    public ApplyListResponse getApplyList(ApplyListRequest request) {
        ApplyListResponse applyListResponse = new ApplyListResponse();

        Page<ApplyFriend> page = new Page<>(request.getPageNum(), request.getPageSize());
        QueryWrapper<ApplyFriend> queryWrapper = buildApplyListQuery(request.getUserUuid(), request.getKey());

        Page<ApplyFriend> applyFriendPage = applyFriendMapper.selectPage(page, queryWrapper);

        long total = applyFriendPage.getTotal();
        if (total == 0) {
            return new ApplyListResponse().setTotal(0);
        }
        //拿到了所有关于userid的好友申请通知 包括作为发送者
        List<ApplyFriend> applyFriendList = applyFriendPage.getRecords();

        HashSet<Long> userUuidSet = new HashSet<>();
        for (ApplyFriend applyFriend : applyFriendList) {
            userUuidSet.add(applyFriend.getUserId());
            userUuidSet.add(applyFriend.getTargetId());
        }
        //包含了用的到的user信息
        HashMap<Long, User> userMap = getUserInfo(userUuidSet);

        List<ApplyFriendVO> applyFriendVOS = new ArrayList<>();
        //遍历查到的好友添加通知  构建VO
        for (ApplyFriend applyFriend : applyFriendList) {
            ApplyFriendVO applyFriendVO = new ApplyFriendVO();
            applyFriendVO.setApplyFriendId(String.valueOf(applyFriend.getId()));
            applyFriendVO.setMsg(applyFriend.getMsg());
            applyFriendVO.setStatus(applyFriend.getStatus());
            applyFriendVO.setTime(applyFriend.getCreatedAt());

            //说明是 我 发出 的好友申请
            if (applyFriend.getUserId().equals(request.getUserUuid())) {
                if (userMap.containsKey(applyFriend.getTargetId())) {
                    User targetUser = userMap.get(applyFriend.getTargetId());

                    applyFriendVO.setUserUuid(String.valueOf(targetUser.getUserId()));
                    applyFriendVO.setAvatar(targetUser.getAvatar());
                    applyFriendVO.setNickname(targetUser.getUserName());
                    applyFriendVO.setIsReceiver(FriendRequestConstants.IS_RECEIVER_NO);
                }
            }//说明是 我 接收到的好友申请
            else {
                if (userMap.containsKey(applyFriend.getUserId())) {
                    User sendUser = userMap.get(applyFriend.getUserId());

                    applyFriendVO.setUserUuid(String.valueOf(sendUser.getUserId()));
                    applyFriendVO.setAvatar(sendUser.getAvatar());
                    applyFriendVO.setNickname(sendUser.getUserName());
                    applyFriendVO.setIsReceiver(FriendRequestConstants.IS_RECEIVER_YES);
                }
            }

            applyFriendVOS.add(applyFriendVO);

        }

        applyListResponse.setData(applyFriendVOS);
        applyListResponse.setTotal(total);

        return applyListResponse;
    }

    //处理好友申请
    @Override
    @Transactional
    public ModifyApplyResponse modifyApply(ModifyApplyRequest request) {
        Long applyFriendId = request.getApplyFriendId();
        ApplyFriend application = applyFriendMapper.selectById(applyFriendId);
        if (application == null) {
            throw new ServiceException("好友申请不存在");
        }
        if (request.getUserUuid() == null || !request.getUserUuid().equals(application.getTargetId())) {
            throw new ServiceException("无权处理该好友申请");
        }

        FriendApplicationStatus newStatus = FriendApplicationStatus.fromCode(request.getStatus());
        switch (newStatus) {
            case ACCEPTED:
                return handleAcceptStatus(applyFriendId);
            case READ:
                handleReadStatus(applyFriendId);
                return new ModifyApplyResponse();
            case REJECTED:
            case EXPIRED:
            default:
                throw new ServiceException("不允许修改为该状态值");

        }
    }

    private ModifyApplyResponse handleAcceptStatus(Long applyFriendId) {
        QueryWrapper<ApplyFriend> applyFriendQueryWrapper = new QueryWrapper<>();
        applyFriendQueryWrapper.eq("id",applyFriendId);

        ApplyFriend applyFriend = new ApplyFriend();
        applyFriend.setStatus(ACCEPTED.getCode());

        applyFriendMapper.update(applyFriend,applyFriendQueryWrapper);

        //添加好友关系   朋友表/session/userSession
        return friendService.addFriend(applyFriendId);
    }

    private void handleReadStatus(Long applyFriendId) {
        UpdateWrapper<ApplyFriend> wrapper = new UpdateWrapper<>();
        //UPDATE applyFriend SET status = 'xx' WHERE id = xxx;
        wrapper.set(FriendRequestConstants.STATUS, READ)
                .eq("id", applyFriendId)
                .eq(FriendRequestConstants.STATUS, UNREAD);
        applyFriendMapper.update(null, wrapper);
    }


    private HashMap<Long, User> getUserInfo(HashSet<Long> userUuidSet) {
        QueryWrapper<User> userQueryWrapper = new QueryWrapper<>();
        userQueryWrapper.in("user_id", userUuidSet);
        List<User> users = userMapper.selectList(userQueryWrapper);

        HashMap<Long, User> userMap = new HashMap<>();
        for (User user : users) {
            userMap.put(user.getUserId(), user);
        }
        return userMap;
    }


    private QueryWrapper<ApplyFriend> buildApplyListQuery(Long userUuid, String key) {
        /**
         * select *
         * from applyFriend
         * (where user_id=xxx or target_id=xxx)
         * and msg LIKE '%hi%'
         */
        //我发出的和我收到的都会查到
        QueryWrapper<ApplyFriend> queryWrapper = new QueryWrapper<>();
        queryWrapper.and(wrapper -> wrapper.eq("user_id", userUuid).or().eq("target_id", userUuid));

        if (key != null && !key.trim().isEmpty()) {
            queryWrapper.and(wrapper -> wrapper.like("msg", key));
        }

        return queryWrapper;
    }

    private AddFriendResponse handleNewFriendApplication(Long senderId, Long receiverId, String msg, FriendApplicationNotification notification) throws Exception {
        ApplyFriend applyFriend = createApplyFriend(senderId, receiverId, msg);
        //落库
        boolean save = this.save(applyFriend);
        if (save) {
            setFriendRequestExpiredTime(applyFriend.getId());
            setFriendRequestExpiredTime(applyFriend.getId());
            //推送通知
            notification.setApplyId(applyFriend.getId());
            pushNotification(receiverId, notification);
        } else {
            log.error("写入数据库失败，sendId:{},receiverId:{}", senderId, receiverId);
            throw new DatabaseException("好友申请写入数据库失败");

        }
        return new AddFriendResponse().setMessage("发送成功").setSuccess(true);
    }


    //在redis里设置好友申请的过期时间
    private void setFriendRequestExpiredTime(Long applyFriendId) {
        String redisKey = FriendRequestConstants.FRIEND_REQUEST_KEY_PREFIX + applyFriendId;
        redisTemplate.opsForValue().set(redisKey, FriendRequestConstants.ACTIVE_STATUS, FriendRequestConstants.FRIEND_REQUEST_EXPIRATION_SECONDS, TimeUnit.SECONDS);
    }

    //调用长连接模块推送好友申请通知
    private void pushNotification(Long receiverId, FriendApplicationNotification notification) throws Exception {
        pushService.pushNewApply(receiverId, notification);
    }

    //创建好友申请实体
    private ApplyFriend createApplyFriend(Long senderId, Long receiverId, String msg) {
        ApplyFriend applyFriend = new ApplyFriend();
        applyFriend.setId(snowflake.nextId());
        applyFriend.setUserId(senderId);
        applyFriend.setTargetId(receiverId);
        applyFriend.setMsg(msg);
        applyFriend.setStatus(FriendApplicationStatus.UNREAD.getCode());
        applyFriend.setCreatedAt(new Date());
        applyFriend.setUpdatedAt(new Date());

        return applyFriend;
    }


    //查找是否存在好友申请
    private ApplyFriend findExistingApplyFriend(Long senderId, Long receiverId) {
        QueryWrapper<ApplyFriend> applyFriendQueryWrapper = new QueryWrapper<>();
        applyFriendQueryWrapper.eq("user_Id", senderId)
                .eq("target_Id", receiverId);
        return applyFriendMapper.selectOne(applyFriendQueryWrapper);
    }


    private FriendApplicationNotification createNotification(User applicant) {
        FriendApplicationNotification notification = new FriendApplicationNotification();
        notification.setApplyUserName(applicant.getUserName());
        return notification;
    }


    private User getUserById(Long userId) {
        User user = userService.getById(userId);
        if (user == null) {
            throw new UserException("用户不存在");
        }
        return user;
    }

}
