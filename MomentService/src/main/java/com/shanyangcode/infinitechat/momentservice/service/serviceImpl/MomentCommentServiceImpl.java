package com.shanyangcode.infinitechat.momentservice.service.serviceImpl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import com.alibaba.spring.util.BeanUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shanyangcode.infinitechat.momentservice.cosntant.ConfigEnum;
import com.shanyangcode.infinitechat.momentservice.cosntant.ErrorEnum;
import com.shanyangcode.infinitechat.momentservice.cosntant.MomentConstants;
import com.shanyangcode.infinitechat.momentservice.data.createComment.CreateCommentRequest;
import com.shanyangcode.infinitechat.momentservice.data.createComment.CreateCommentResponse;
import com.shanyangcode.infinitechat.momentservice.data.createComment.MomentCommentDTO;
import com.shanyangcode.infinitechat.momentservice.data.createMoment.MomentVo;
import com.shanyangcode.infinitechat.momentservice.data.deleteComment.DeleteCommentRequest;
import com.shanyangcode.infinitechat.momentservice.data.deleteComment.DeleteCommentResponse;
import com.shanyangcode.infinitechat.momentservice.exception.DataBaseException;
import com.shanyangcode.infinitechat.momentservice.exception.UserException;
import com.shanyangcode.infinitechat.momentservice.model.MomentComment;
import com.shanyangcode.infinitechat.momentservice.model.User;
import com.shanyangcode.infinitechat.momentservice.model.vo.MomentCommentVO;
import com.shanyangcode.infinitechat.momentservice.service.MomentCommentService;
import com.shanyangcode.infinitechat.momentservice.mapper.MomentCommentMapper;
import com.shanyangcode.infinitechat.momentservice.service.MomentService;
import com.shanyangcode.infinitechat.momentservice.service.NotificationService;
import com.shanyangcode.infinitechat.momentservice.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.zip.DataFormatException;

/**
 * @author 雒勇涛
 * @description 针对表【moment_comment(朋友圈评论)】的数据库操作Service实现
 * @createDate 2025-09-07 20:17:28
 */
@Service
@Slf4j
public class MomentCommentServiceImpl extends ServiceImpl<MomentCommentMapper, MomentComment> implements MomentCommentService {

    private final Snowflake snowflake;
    private final UserService userService;
    @Autowired
    @Lazy  // 使用延迟加载避免循环依赖
    private  MomentService momentService;
    private final NotificationService notificationService;


    @Autowired
    public MomentCommentServiceImpl(UserService userService,NotificationService notificationService) {
        this.notificationService = notificationService;
        this.snowflake = IdUtil.getSnowflake(
                Integer.parseInt(ConfigEnum.WORKED_ID.getValue()),
                Integer.parseInt(ConfigEnum.DATACENTER_ID.getValue())
        );
        this.userService = userService;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public CreateCommentResponse createMomentComment(CreateCommentRequest createCommentRequest) throws Exception {
        MomentCommentVO commentWithNotification = createCommentWithNotification(createCommentRequest.getMomentId(), createCommentRequest.getMomentCommentDTO());

        CreateCommentResponse createCommentResponse = new CreateCommentResponse();

        BeanUtil.copyProperties(commentWithNotification,createCommentResponse);
        return createCommentResponse;
    }


    //创建comment实体落库并发送通知
    public MomentCommentVO createCommentWithNotification(Long momentId, MomentCommentDTO momentCommentDTO) throws Exception {
        //创建moment实体落库
        MomentCommentVO momentCommentVO = createComment(momentId, momentCommentDTO);


        //推送朋友圈评论通知
        Long momentOwnerId = momentService.getMomentOwnerId(momentId);
        if (momentOwnerId != null && !momentOwnerId.equals(momentCommentDTO.getUserId())) {
            notificationService.sendInteractionNotification(momentCommentDTO.getUserId(), momentId, Collections.singletonList(momentOwnerId));
        }
        return momentCommentVO;
    }


    public MomentCommentVO createComment(Long momentId, MomentCommentDTO momentCommentDTO) {
        MomentComment momentComment = new MomentComment();

        momentComment.setCommentId(snowflake.nextId());
        momentComment.setMomentId(momentId);
        momentComment.setComment(momentCommentDTO.getComment());
        momentComment.setUserId(momentCommentDTO.getUserId());
        momentComment.setIsDelete(MomentConstants.NOT_DELETED);

        //设置父评论(如果有)
        if (momentCommentDTO.getParentCommentId() != null) {
            momentComment.setParentCommentId(momentCommentDTO.getParentCommentId());
        }

        boolean save = this.save(momentComment);
        if (!save) {
            log.error("评论保存失败：朋友圈id{},用户id{}", momentComment.getMomentId(), momentComment.getUserId());
            throw new DataBaseException("评论保存失败");
        }

        return MomentCommentVOBuild(momentComment);
    }


    private MomentCommentVO MomentCommentVOBuild(MomentComment momentComment) {
        MomentCommentVO momentCommentVO = new MomentCommentVO();
        BeanUtil.copyProperties(momentComment, momentCommentVO);



        User user = userService.getById(momentComment.getUserId());
        momentCommentVO.setUserName(user.getUserName());

        //设置父评论(如果有)
        if (momentComment.getParentCommentId() != null) {
            momentCommentVO.setParentCommentId(momentComment.getParentCommentId());
            setParentCommentInfo(momentComment.getParentCommentId(), momentCommentVO);
        }

        return momentCommentVO;
    }


    //通过parentCommentId查到父评论的用户以及用户名
    private void setParentCommentInfo(Long parentCommentId, MomentCommentVO momentCommentVO) {
        MomentComment parentComment = this.getById(parentCommentId);

        if (parentComment != null) {
            User parentUser = userService.getById(parentComment.getUserId());

            momentCommentVO.setParentUserName(parentUser.getUserName());
        }
    }


    //删除评论
    @Override
    @Transactional(rollbackFor = Exception.class)
    public DeleteCommentResponse deleteComment(DeleteCommentRequest deleteCommentRequest) {
        deleteCommentByType(deleteCommentRequest.getMomentId(), deleteCommentRequest.getCommentId(), deleteCommentRequest.getUserId());

        return new DeleteCommentResponse().setMessage(MomentConstants.DELETE_COMMENT_SUCCESS_MSG);

    }

    private void deleteCommentByType(Long momentId, Long commentId, Long userId) {
        //删除当前评论
        deleteCurrentComment(momentId, commentId, userId);

        //删除子评论
        deleteChildComments(momentId, commentId);
    }

    private void deleteCurrentComment(Long momentId, Long commentId, Long userId) {
        //查询评论
        MomentComment comment = findCommentById(momentId, commentId, userId);
        // 没查到评论或不是当前发起人进行的评论，则返回错误信息
        if (comment == null) {
            log.error("删除评论失败：找不到评论记录，朋友圈ID: {}, 评论ID: {}, 用户ID: {}",
                    momentId, commentId, userId);

            throw new UserException(ErrorEnum.DELETE_MOMENT_COMMENT_FAIL_msg);
        }

        comment.setIsDelete(MomentConstants.DELETED);
        comment.setUpdateTime(new Date());

        boolean update = this.updateById(comment);
        if (!update) {
            log.error("删除评论失败");
            throw new DataBaseException("数据库异常");
        }

    }

    private void deleteChildComments(Long momentId, Long commentId) {
        //删除父评论为该评论的评论
        QueryWrapper<MomentComment> commentQueryWrapper = new QueryWrapper<>();
        commentQueryWrapper.eq(MomentConstants.FIELD_MOMENT_ID, momentId)
                .eq(MomentConstants.FIELD_PARENT_COMMENT_ID, commentId);

        MomentComment momentComment = new MomentComment();
        momentComment.setIsDelete(MomentConstants.DELETED);
        momentComment.setUpdateTime(new Date());

        this.update(momentComment, commentQueryWrapper);

    }


    private MomentComment findCommentById(Long momentId, Long commentId, Long userId) {
        QueryWrapper<MomentComment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(MomentConstants.FIELD_MOMENT_ID, momentId)
                .eq(MomentConstants.FIELD_COMMENT_ID, commentId)
                .eq(MomentConstants.FIELD_USER_ID, userId);
        return this.getById(queryWrapper);
    }





}




