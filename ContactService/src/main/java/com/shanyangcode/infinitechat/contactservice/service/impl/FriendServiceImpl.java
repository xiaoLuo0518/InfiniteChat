package com.shanyangcode.infinitechat.contactservice.service.impl;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shanyangcode.infinitechat.contactservice.constants.ConfigEnum;
import com.shanyangcode.infinitechat.contactservice.constants.FriendServiceConstants;
import com.shanyangcode.infinitechat.contactservice.constants.SessionType;
import com.shanyangcode.infinitechat.contactservice.data.blockFriend.BlockFriendRequest;
import com.shanyangcode.infinitechat.contactservice.data.blockFriend.BlockFriendResponse;
import com.shanyangcode.infinitechat.contactservice.data.deleteFriend.DeleteFriendRequest;
import com.shanyangcode.infinitechat.contactservice.data.deleteFriend.DeleteFriendResponse;
import com.shanyangcode.infinitechat.contactservice.data.friendDetail.FriendDetailRequest;
import com.shanyangcode.infinitechat.contactservice.data.friendDetail.FriendDetailResponse;
import com.shanyangcode.infinitechat.contactservice.data.modifyApply.ModifyApplyResponse;
import com.shanyangcode.infinitechat.contactservice.data.searchUser.SearchUserResponse;
import com.shanyangcode.infinitechat.contactservice.dto.push.NewSessionNotification;
import com.shanyangcode.infinitechat.contactservice.exception.ServiceException;
import com.shanyangcode.infinitechat.contactservice.mapper.*;
import com.shanyangcode.infinitechat.contactservice.model.*;
import com.shanyangcode.infinitechat.contactservice.service.FriendService;
import com.shanyangcode.infinitechat.contactservice.service.PushService;
import com.shanyangcode.infinitechat.contactservice.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * @author 雒勇涛
 * @description 针对表【friend(联系人表)】的数据库操作Service实现
 * @createDate 2025-09-09 20:28:36
 */
@Service
public class FriendServiceImpl extends ServiceImpl<FriendMapper, Friend> implements FriendService {
    @Autowired
    private SessionMapper sessionMapper;
    private final Snowflake snowflake;
    @Autowired
    private UserSessionMapper userSessionMapper;
    @Autowired
    private ApplyFriendMapper applyFriendMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private PushService pushService;
    @Autowired
    private UserService userService;

    public FriendServiceImpl() {
        this.snowflake = IdUtil.getSnowflake(
                Integer.parseInt(ConfigEnum.WORKED_ID.getValue()),
                Integer.parseInt(ConfigEnum.DATACENTER_ID.getValue())
        );
    }

    @Override
    @Transactional
    public DeleteFriendResponse deleteFriend(DeleteFriendRequest request) {
        Long userId = request.getUserUuid();
        Long friendId = request.getReceiveUserUuid();

        deleteFriendRecords(userId, friendId);
        deleteSessionRecords(userId, friendId);

        return new DeleteFriendResponse().setMessage("删除好友成功");
    }

    @Override
    public BlockFriendResponse blockFriend(BlockFriendRequest request) {
        Long userId = request.getUserUuid();
        Long friendId = request.getReceiveUserUuid();
        QueryWrapper<Friend> friendQueryWrapper = new QueryWrapper<>();
        friendQueryWrapper
                .eq("user_id", userId)
                .eq("friend_id", friendId);

        Friend friend = this.getOne(friendQueryWrapper);
        if (friend == null) {
            throw new ServiceException(FriendServiceConstants.FRIEND_NOT_EXIST);
        }

        friend.setStatus(FriendServiceConstants.FRIEND_STATUS_BLOCKED);
        this.updateById(friend);

        return new BlockFriendResponse().setMessage("拉黑好友成功");
    }

    @Override
    public ModifyApplyResponse addFriend(Long applyFriendId) {

        //targetId是我的id  既然能操作状态 我必定是好友申请的接收者
        ApplyFriend applyFriend = applyFriendMapper.selectById(applyFriendId);
        Long applicantId = applyFriend.getUserId();
        Long myId = applyFriend.getTargetId();


        //两条记录  双向记录好友关系
        createFriendRelations(applicantId, myId);

        Long sessionId = createSession();
        //也是两条记录
        createUserSession(applicantId, myId, sessionId);

        //成功添加好友  推送通知
        User user = userMapper.selectById(myId);
        sendPushNotification(user, applicantId, sessionId);

        return buildModifyFriendApplicationResponse(applicantId, sessionId);
    }

    @Override
    public FriendDetailResponse getFriendDetails(FriendDetailRequest request) {
        User friendUser = userService.getById(request.getFriendUuid());
        validateFriendUser(friendUser);

        FriendDetailResponse response = new FriendDetailResponse();
        response.setUserUuid(String.valueOf(friendUser.getUserId()))
                .setNickname(friendUser.getUserName())
                .setAvatar(friendUser.getAvatar())
                .setEmail(friendUser.getEmail())
                .setPhone(friendUser.getPhone())
                .setSignature(friendUser.getSignature())
                .setGender(friendUser.getGender())
                .setSessionId(populateSessionId(request.getUserUuid(), request.getFriendUuid()))
                .setStatus(populateFriendStatus(request.getUserUuid(), request.getFriendUuid()));

        return response;
    }

    private String populateSessionId(Long userId, Long friendId) {
        Long commonSessionId = userSessionMapper.findCommonSingleChatSessionId(userId, friendId);
        if (commonSessionId == null) {
            return "0";
        } else {
            return String.valueOf(commonSessionId);
        }
    }

    private int populateFriendStatus(Long userId, Long friendId) {
        QueryWrapper<Friend> wrapper = new QueryWrapper<>();
        wrapper.eq("friend_id", friendId)
                .eq("user_id", userId);
        Friend friend = this.getOne(wrapper);
        if (friend != null) {
            return friend.getStatus();
        } else {
            return FriendServiceConstants.FRIEND_STATUS_NON_FRIEND;
        }
    }

    private void validateFriendUser(User friendUser) {
        switch (friendUser.getStatus()) {
            case FriendServiceConstants.USER_STATUS_BANNED:
                throw new ServiceException(FriendServiceConstants.USER_BANNED);
            case FriendServiceConstants.USER_STATUS_DELETED:
                throw new ServiceException(FriendServiceConstants.USER_DELETED);
            default:
                break;
        }
    }

    //给好友申请的发送者推送新的会话通知
    private void sendPushNotification(User user, Long applicantId, Long sessionId) {
        NewSessionNotification newSessionNotification = new NewSessionNotification();
        newSessionNotification.setUserId(String.valueOf(user.getUserId()))
                .setAvatar(user.getAvatar())
                .setSessionId(String.valueOf(sessionId))
                .setSessionName(user.getUserName())
                .setSessionType(SessionType.SINGLE.getValue());

        pushService.pushNewSession(applicantId, newSessionNotification);
    }


    private ModifyApplyResponse buildModifyFriendApplicationResponse(Long applicantId, Long sessionId) {
        User user = userMapper.selectById(applicantId);

        ModifyApplyResponse response = new ModifyApplyResponse();

        response.setUserId(String.valueOf(user.getUserId()));
        response.setSessionId(String.valueOf(sessionId));
        response.setSessionType(SessionType.SINGLE.getValue());
        response.setSessionName(user.getUserName());
        response.setAvatar(user.getAvatar());


        return response;
    }

    private void createUserSession(Long userId, Long targetId, Long sessionId) {
        UserSession userSession1 = new UserSession();
        userSession1.setId(snowflake.nextId());
        userSession1.setSessionId(sessionId);
        userSession1.setUserId(userId);
        userSession1.setRole(FriendServiceConstants.USER_ROLE_NORMAL);
        userSession1.setStatus(FriendServiceConstants.FRIEND_STATUS_ACTIVE);

        UserSession userSession2 = new UserSession();
        userSession2.setId(snowflake.nextId());
        userSession2.setUserId(targetId);
        userSession2.setSessionId(sessionId);
        userSession2.setRole(FriendServiceConstants.USER_ROLE_NORMAL);
        userSession2.setStatus(FriendServiceConstants.FRIEND_STATUS_ACTIVE);

        int userSessionSaved1 = userSessionMapper.insert(userSession1);
        int userSessionSaved2 = userSessionMapper.insert(userSession2);
        if (userSessionSaved1 <= 0 || userSessionSaved2 <= 0) {
            throw new ServiceException(FriendServiceConstants.CREATE_USER_SESSION_FAILED);
        }

    }

    private Long createSession() {
        Session session = new Session();
        session.setId(snowflake.nextId());
        session.setName(FriendServiceConstants.EMPTY_STRING);
        session.setType(SessionType.SINGLE.getValue());
        session.setStatus(FriendServiceConstants.FRIEND_STATUS_ACTIVE);

        int insert = sessionMapper.insert(session);
        if (insert<1){
            log.error("写入session表失败！");
        }

        return session.getId();
    }


    private void createFriendRelations(Long userId, Long friendId) {
        Friend friend1 = new Friend();
        friend1.setId(snowflake.nextId());
        friend1.setUserId(userId);
        friend1.setFriendId(friendId);
        friend1.setStatus(FriendServiceConstants.FRIEND_STATUS_ACTIVE);

        Friend friend2 = new Friend();
        friend2.setId(snowflake.nextId());
        friend2.setUserId(friendId);
        friend2.setFriendId(userId);
        friend2.setStatus(FriendServiceConstants.FRIEND_STATUS_ACTIVE);

        boolean save1 = this.save(friend1);
        boolean save2 = this.save(friend2);

        if (!save1 || !save2) {
            throw new ServiceException(FriendServiceConstants.ADD_FRIEND_FAILED);
        }
    }


    private void deleteSessionRecords(Long userId, Long friendId) {
        //根据userId和friendId找到对应的sessionId  但是session表并不记录用户 需要用到userSession表 使用内连接查询
        List<Session> sessions = sessionMapper.findCommonSingleChatSessions(userId, friendId);

        List<Long> sessionIds = new ArrayList<>();

        for (Session session : sessions) {
            sessionIds.add(session.getId());
        }

        if (!sessionIds.isEmpty()) {
            QueryWrapper<UserSession> wrapper = new QueryWrapper<>();
            wrapper.in("session_id", sessionIds);

            userSessionMapper.delete(wrapper);

            sessionMapper.deleteBatchIds(sessionIds);
        }
    }

    private void deleteFriendRecords(Long userId, Long friendId) {
        QueryWrapper<Friend> friendWrapper = new QueryWrapper<>();
        friendWrapper
                .nested(wrapper -> wrapper.eq("user_id", userId).eq("friend_id", friendId))
                .or()
                .nested(wrapper -> wrapper.eq("user_id", friendId).eq("friend_id", userId));
        this.remove(friendWrapper);
    }

}




