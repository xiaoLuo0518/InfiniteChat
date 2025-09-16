package com.shanyangcode.infinitechat.momentservice.service.serviceImpl;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shanyangcode.infinitechat.momentservice.common.Result;
import com.shanyangcode.infinitechat.momentservice.cosntant.ConfigEnum;
import com.shanyangcode.infinitechat.momentservice.cosntant.ErrorEnum;
import com.shanyangcode.infinitechat.momentservice.cosntant.MomentConstants;
import com.shanyangcode.infinitechat.momentservice.data.createLike.CreateLikeRequest;
import com.shanyangcode.infinitechat.momentservice.data.createLike.CreateLikeResponse;
import com.shanyangcode.infinitechat.momentservice.data.deleteLike.DeleteLikeRequest;
import com.shanyangcode.infinitechat.momentservice.data.deleteLike.DeleteLikeResponse;
import com.shanyangcode.infinitechat.momentservice.data.deleteMoment.DeleteMomentRequest;
import com.shanyangcode.infinitechat.momentservice.data.deleteMoment.DeleteMomentResponse;
import com.shanyangcode.infinitechat.momentservice.exception.DataBaseException;
import com.shanyangcode.infinitechat.momentservice.exception.UserException;
import com.shanyangcode.infinitechat.momentservice.model.MomentLike;
import com.shanyangcode.infinitechat.momentservice.mapper.MomentLikeMapper;
import com.shanyangcode.infinitechat.momentservice.service.MomentLikeService;
import com.shanyangcode.infinitechat.momentservice.service.MomentService;
import com.shanyangcode.infinitechat.momentservice.service.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author 雒勇涛
 * @description 针对表【moment_like(朋友圈点赞)】的数据库操作Service实现
 * @createDate 2025-09-04 10:51:22
 */

/**
 * 朋友圈点赞服务实现类
 * 处理朋友圈点赞的创建和删除
 */
@Service
@Slf4j
public class MomentLikeServiceImpl extends ServiceImpl<MomentLikeMapper, MomentLike> implements MomentLikeService {

    private final Snowflake snowflake;

    private final NotificationService notificationService;

    @Lazy  // 使用延迟加载避免循环依赖
    @Autowired
    private  MomentService momentService;

    @Autowired
    public MomentLikeServiceImpl(NotificationService notificationService) {
        this.notificationService = notificationService;
        this.snowflake = IdUtil.getSnowflake(
                Integer.parseInt(ConfigEnum.WORKED_ID.getValue()),
                Integer.parseInt(ConfigEnum.DATACENTER_ID.getDateTimeFormat())
        );
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public CreateLikeResponse likeMomentResponse(Long momentId, CreateLikeRequest request) throws Exception {
        Long likeId = createLikeWithNotification(momentId, request.getUserId());

        CreateLikeResponse response = new CreateLikeResponse();
        response.setLikeId(likeId);

        return response;
    }

    /**
     * 创建点赞并发送通知
     *
     * @param momentId 朋友圈ID
     * @param userId 用户ID
     * @return likeId 点赞ID
     * @throws Exception 可能发生的异常
     */

    private Long createLikeWithNotification(Long momentId, @NotNull(message = "用户ID不能为空") Long userId) throws Exception {
        //1.创建点赞实体并保存到数据库
        Long likeId = createLike(momentId, userId);

        //2.发送通知
        // 获取朋友圈所有者Id
        Long momentOwnerId = momentService.getMomentOwnerId(momentId);
        List<Long> receiverIds = new ArrayList<>();
        // 如果是自己点赞自己的朋友圈，不发送通知
        if (momentOwnerId != null && !momentOwnerId.equals(userId)) {
            receiverIds.add(momentOwnerId);
            // 发送点赞通知
            notificationService.sendInteractionNotification(userId, momentId, receiverIds);
        }

        return likeId;
    }


    @Override
    //落库
    public Long createLike(Long momentId, Long userId) {
        MomentLike momentLike = new MomentLike();
        momentLike.setLikeId(snowflake.nextId());
        momentLike.setMomentId(momentId);
        momentLike.setUserId(userId);

        boolean save = this.save(momentLike);
        if (save) {
            log.debug("用户 {} 对朋友圈 {} 创建了点赞, 点赞ID: {}", userId, momentId, momentLike.getLikeId());
        }
        return momentLike.getLikeId();
    }

    @Override
    public DeleteLikeResponse deleteMomentLikeResponse(DeleteLikeRequest deleteLikeRequest) {
        QueryWrapper<MomentLike> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(MomentConstants.FIELD_COMMENT_ID,deleteLikeRequest.getMomentId())
                .eq(MomentConstants.FIELD_LIKE_ID,deleteLikeRequest.getLikeId())
                .eq(MomentConstants.FIELD_USER_ID,deleteLikeRequest.getUserId());

        MomentLike momentLike = this.getById(queryWrapper);

        if (momentLike==null){
            log.error("删除点赞失败，找不到点赞记录，朋友圈id：{}，点赞id：{}，用户id：{}",deleteLikeRequest.getMomentId(),deleteLikeRequest.getLikeId(),deleteLikeRequest.getUserId());
            throw new UserException(ErrorEnum.DELETE_MOMENT_LIKE_FAILED_MSG);
        }

        momentLike.setIsDelete(MomentConstants.DELETED);
        momentLike.setUpdateTime(new Date());

        boolean save = this.save(momentLike);
        if (!save){
            throw new DataBaseException(ErrorEnum.DATABASE_ERROR.getCode(),ErrorEnum.DATABASE_ERROR.getMessage());
        }
        log.info("删除点赞成功，朋友圈id：{}，点赞id：{}，用户id：{}",deleteLikeRequest.getMomentId(),deleteLikeRequest.getLikeId(),deleteLikeRequest.getUserId());

        return new DeleteLikeResponse().setMessage(MomentConstants.DELETE_LIKE_SUCCESS_MSG);
    }



}




