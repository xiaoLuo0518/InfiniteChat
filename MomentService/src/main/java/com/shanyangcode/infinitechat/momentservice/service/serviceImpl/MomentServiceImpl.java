package com.shanyangcode.infinitechat.momentservice.service.serviceImpl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import com.alibaba.nacos.shaded.com.google.gson.Gson;
import com.alibaba.nacos.shaded.com.google.gson.reflect.TypeToken;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shanyangcode.infinitechat.momentservice.cosntant.ConfigEnum;
import com.shanyangcode.infinitechat.momentservice.cosntant.ErrorEnum;
import com.shanyangcode.infinitechat.momentservice.cosntant.MomentConstants;
import com.shanyangcode.infinitechat.momentservice.data.createMoment.CreateMomentRequest;
import com.shanyangcode.infinitechat.momentservice.data.createMoment.CreateMomentResponse;
import com.shanyangcode.infinitechat.momentservice.data.deleteMoment.DeleteMomentRequest;
import com.shanyangcode.infinitechat.momentservice.data.deleteMoment.DeleteMomentResponse;
import com.shanyangcode.infinitechat.momentservice.data.getMomentList.*;
import com.shanyangcode.infinitechat.momentservice.exception.DataBaseException;
import com.shanyangcode.infinitechat.momentservice.exception.UserException;
import com.shanyangcode.infinitechat.momentservice.mapper.MomentMapper;
import com.shanyangcode.infinitechat.momentservice.model.Moment;
import com.shanyangcode.infinitechat.momentservice.model.MomentComment;
import com.shanyangcode.infinitechat.momentservice.model.MomentLike;
import com.shanyangcode.infinitechat.momentservice.model.User;
import com.shanyangcode.infinitechat.momentservice.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;


/**
 * @ClassName MomentServiceImpl
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/1 10:06
 */
@Service
@Slf4j

public class MomentServiceImpl extends ServiceImpl<MomentMapper, Moment> implements MomentService {

    private final Gson gson = new Gson();

    private final FriendServiceImpl friendService;
    private final NotificationService notificationService;
    private final MomentMapper momentMapper;
    private final Snowflake snowflake;
    private final UserService userService;
    private final MomentLikeService momentLikeService;
    private final MomentCommentService momentCommentService;

    @Autowired
    public MomentServiceImpl(FriendServiceImpl friendService, NotificationService notificationService, MomentMapper momentMapper, UserService userService, MomentLikeService momentLikeService, MomentCommentService momentCommentService) {
        this.friendService = friendService;
        this.notificationService = notificationService;
        this.momentMapper = momentMapper;
        this.userService = userService;
        this.momentLikeService = momentLikeService;
        this.momentCommentService = momentCommentService;
        this.snowflake = IdUtil.getSnowflake(
                Integer.parseInt(ConfigEnum.WORKED_ID.getValue()),
                Integer.parseInt(ConfigEnum.DATACENTER_ID.getDateTimeFormat())
        );
    }


    //创建朋友圈并推送给好友
    @Override
    @Transactional(rollbackFor = Exception.class)
    public CreateMomentResponse createMoment(CreateMomentRequest createMomentRequest) throws Exception {
        Long userId = Long.valueOf(createMomentRequest.getUserId());

        return createMomentWithNotification(userId, createMomentRequest.getText(), createMomentRequest.getMedialUrl());
    }


    private CreateMomentResponse createMomentWithNotification(Long userId, String text, List<String> medialUrl) throws Exception {
        //保存朋友圈
        CreateMomentResponse response = saveMoment(userId, text, medialUrl);

        //发通知，发送给我的朋友
        List<Long> friendIds = friendService.getFriendIds(userId);
        User user = userService.getById(userId);
        String avatar = user != null ? user.getAvatar() : null;
        notificationService.sendMomentCreationNotification(userId, avatar, response.getMomentId(), friendIds);
        return response;
    }


    public CreateMomentResponse saveMoment(Long userId, String text, List<String> medialUrls) {
        //将url列表转化为json字符串
        String mediaUrl = gson.toJson(medialUrls);

        //创建朋友圈实体
        Moment moment = createMomentEntity(userId, text, mediaUrl);

        //保存到数据库
        if (momentMapper.insert(moment) < 1) {
            throw new DataBaseException(MomentConstants.ERROR_SAVE_FAILED);
        }
        log.info(MomentConstants.LOG_SAVE_SUCCESS, moment);

        //转换为vo对象返回
        return convertToMomentVO(moment, medialUrls);
    }


    //创建moment实体
    private Moment createMomentEntity(Long userId, String text, String mediaUrl) {
        Moment moment = new Moment();

        moment.setMomentId(snowflake.nextId());
        moment.setText(text);
        moment.setMediaUrl(mediaUrl);
        moment.setUserId(userId);

        return moment;
    }


    //返回的对象mediaUrl应该是List类型
    private CreateMomentResponse convertToMomentVO(Moment moment, List<String> urls) {
        CreateMomentResponse response = new CreateMomentResponse();
        BeanUtil.copyProperties(moment, response);
        response.setMediaUrls(urls);
        return response;
    }


    @Override
    public Long getMomentOwnerId(Long momentId) {
        log.info(momentId.toString());
        QueryWrapper<Moment> momentQueryWrapper = new QueryWrapper<>();
        momentQueryWrapper.eq("moment_id",momentId);

        Moment moment = this.getOne(momentQueryWrapper);

        if (moment==null){
            log.error("null");
        }
        return moment != null ? moment.getUserId() : null;
    }


    //删除一条朋友圈
    @Override
    @Transactional(rollbackFor = Exception.class)
    public DeleteMomentResponse deleteMoment(DeleteMomentRequest deleteMomentRequest) {
        Long momentId = deleteMomentRequest.getMomentId();
        Long userId = deleteMomentRequest.getUserId();

        //删除相关信息(评论/点赞)
        deleteAssociatedLike(momentId);
        deleteAssociatedComment(momentId);


        Moment moment = validateMomentOwner(momentId, userId);
        moment.setDeleteTime(new Date());
        moment.setUpdateTime(new Date());


        //更新朋友圈记录
        QueryWrapper<Moment> momentQueryWrapper = createQueryWrapper(momentId, userId);
        boolean update = this.update(momentQueryWrapper);

        if (!update) {
            throw new DataBaseException(ErrorEnum.DATABASE_ERROR.getMessage());
        }

        return new DeleteMomentResponse().setMessage(MomentConstants.DELETE_MOMENT_SUCCESS_MSG);
    }

    //获取朋友圈列表
    @Override
    public GetMomentListResponse getMomentList(GetMomentListRequest request) {
        Long userId = request.getUserId();
        //查询自己和自己的好友
        List<Long> friendIds = friendService.getFriendIds(userId);
        friendIds.add(userId);

        //查询用户信息
        Map<Long, User> userInfoMap = getUserInfoMap(friendIds);

        //查询朋友圈
        QueryWrapper<Moment> momentQueryWrapper = new QueryWrapper<>();
        momentQueryWrapper.in("user_id", friendIds)
                .ge("update_time", request.getTime());

        List<Moment> momentList = this.list(momentQueryWrapper);


        List<Long> momentIds = new ArrayList<>();
        for (Moment moment : momentList) {
            momentIds.add(moment.getMomentId());
        }

        //查询点赞
        QueryWrapper<MomentLike> momentLikeQueryWrapper = new QueryWrapper<>();
        momentLikeQueryWrapper.in("moment_id",momentIds).ge("update_time",request.getTime());
        List<MomentLike> likeList = momentLikeService.list(momentLikeQueryWrapper);

        //查询评论
        QueryWrapper<MomentComment> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("moment_id",momentIds).ge("update_time",request.getTime());
        List<MomentComment> commentList = momentCommentService.list(queryWrapper);

        //组装结果
        ArrayList<Long> deleteMoment = new ArrayList<>();
        ArrayList<Long> deleteLike = new ArrayList<>();
        ArrayList<Long> deleteComment = new ArrayList<>();

        ArrayList<MomentVO> createMoment = new ArrayList<>();
        ArrayList<MomentLikeVO> createLike = new ArrayList<>();
        ArrayList<MomentCommentVO> createComment = new ArrayList<>();

        for (Moment moment: momentList){
            // 不是自己的好友直接过滤掉
            if (!userInfoMap.containsKey(moment.getUserId())){
                continue;
            }

            if (moment.getDeleteTime() != null){
                deleteMoment.add(moment.getMomentId());

                continue;
            }

            User user = userInfoMap.get(moment.getUserId());
            MomentVO momentVO = new MomentVO();
            momentVO.setMomentId(moment.getMomentId());
            momentVO.setUserId(moment.getUserId());
            momentVO.setUserName(user.getUserName());
            momentVO.setUserAvatar(user.getAvatar());
            momentVO.setText(moment.getText());
            momentVO.setMediaUrl(gson.fromJson(moment.getMediaUrl(), new TypeToken<List<String>>(){}.getType()));
            momentVO.setCreateTime(moment.getCreateTime());
            momentVO.setUpdateTime(moment.getUpdateTime());
            momentVO.setDeleteTime(moment.getDeleteTime());

            createMoment.add(momentVO);
        }
        for (MomentComment momentComment: commentList){
            // 不是自己的好友直接过滤掉
            if (!userInfoMap.containsKey(momentComment.getUserId())){
                continue;
            }

            if (momentComment.getIsDelete() != 0){
                deleteComment.add(momentComment.getCommentId());

                continue;
            }

            User user = userInfoMap.get(momentComment.getUserId());
            MomentCommentVO momentCommentVO = new MomentCommentVO();
            momentCommentVO.setMomentId(momentComment.getCommentId());
            momentCommentVO.setMomentId(momentComment.getMomentId());
            momentCommentVO.setUserId(momentComment.getUserId());
            momentCommentVO.setUserName(user.getUserName());
            momentCommentVO.setParentCommentId(momentComment.getParentCommentId());
            momentCommentVO.setComment(momentComment.getComment());
            momentCommentVO.setCreateTime(momentComment.getCreateTime());
            momentCommentVO.setUpdateTime(momentComment.getCreateTime());

            createComment.add(momentCommentVO);
        }

        for (MomentLike momentLike: likeList){
            // 不是自己的好友直接过滤掉
            if (!userInfoMap.containsKey(momentLike.getUserId())){
                continue;
            }

            if (momentLike.getIsDelete() != 0){
                deleteLike.add(momentLike.getLikeId());

                continue;
            }

            User user = userInfoMap.get(momentLike.getUserId());
            MomentLikeVO like = new MomentLikeVO();
            like.setLikeId(momentLike.getLikeId());
            like.setMomentId(momentLike.getMomentId());
            like.setUserId(like.getUserId());
            like.setUserName(user.getUserName());
            like.setUserAvatar(user.getAvatar());

            createLike.add(like);
        }

        GetMomentListResponse response = new GetMomentListResponse();
        response.setCreateMoment(createMoment)
                .setCreateLike(createLike)
                .setCreateComment(createComment)
                .setDeleteMoment(deleteMoment)
                .setDeleteLike(deleteLike)
                .setDeleteComment(deleteComment);

        return response;
    }

    //获取用户id与用户实体的map映射
    private Map<Long, User> getUserInfoMap(List<Long> userIds) {
        QueryWrapper<User> userQueryWrapper = new QueryWrapper<>();
        userQueryWrapper.in("user_id", userIds);

        List<User> list = userService.list(userQueryWrapper);
        HashMap<Long, User> userMap = new HashMap<>();
        for (User user : list) {
            userMap.put(user.getUserId(), user);
        }

        return userMap;
    }


    private void deleteAssociatedComment(Long momentId) {
        QueryWrapper<MomentComment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(MomentConstants.FIELD_MOMENT_ID, momentId);

        //如果字段有逻辑删除标志 就会执行逻辑删除 反之是物理删除
        momentCommentService.remove(queryWrapper);
    }

    private void deleteAssociatedLike(Long momentId) {
        QueryWrapper<MomentLike> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(MomentConstants.FIELD_MOMENT_ID, momentId);

        //如果字段有逻辑删除标志 就会执行逻辑删除 反之是物理删除
        momentLikeService.remove(queryWrapper);

    }


    //验证朋友圈是否是该userId所属的
    private Moment validateMomentOwner(Long momentId, Long userId) {
        QueryWrapper<Moment> momentQueryWrapper = createQueryWrapper(momentId, userId);
        Moment moment = this.getOne(momentQueryWrapper);
        if (moment == null) {
            log.error("无权操作该朋友圈");
            throw new UserException(ErrorEnum.DELETE_MOMENT_FAILED_MSG, ErrorEnum.DELETE_MOMENT_FAILED_MSG.getMessage());
        }

        return moment;
    }


    private QueryWrapper<Moment> createQueryWrapper(Long momentId, Long userId) {
        QueryWrapper<Moment> momentQueryWrapper = new QueryWrapper<>();
        momentQueryWrapper.eq(MomentConstants.FIELD_MOMENT_ID, momentQueryWrapper)
                .eq(MomentConstants.FIELD_USER_ID, userId);

        return momentQueryWrapper;
    }


}
