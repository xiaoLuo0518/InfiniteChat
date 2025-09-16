package com.shanyangcode.infinitechat.contactservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.shanyangcode.infinitechat.contactservice.constants.*;
import com.shanyangcode.infinitechat.contactservice.data.getGroupDetail.GetGroupDetailRequest;
import com.shanyangcode.infinitechat.contactservice.data.getGroupDetail.GetGroupDetailResponse;
import com.shanyangcode.infinitechat.contactservice.data.kickGroup.KickGroupMembersRequest;
import com.shanyangcode.infinitechat.contactservice.data.kickGroup.KickGroupMembersResponse;
import com.shanyangcode.infinitechat.contactservice.exception.GroupException;
import com.shanyangcode.infinitechat.contactservice.exception.ServiceException;
import com.shanyangcode.infinitechat.contactservice.exception.UserException;
import com.shanyangcode.infinitechat.contactservice.mapper.SessionMapper;
import com.shanyangcode.infinitechat.contactservice.mapper.UserMapper;
import com.shanyangcode.infinitechat.contactservice.mapper.UserSessionMapper;
import com.shanyangcode.infinitechat.contactservice.model.Session;
import com.shanyangcode.infinitechat.contactservice.model.User;
import com.shanyangcode.infinitechat.contactservice.model.UserSession;
import com.shanyangcode.infinitechat.contactservice.service.KickGroupService;
import com.shanyangcode.infinitechat.contactservice.service.SessionService;
import com.shanyangcode.infinitechat.contactservice.service.UserSessionService;
import com.sun.xml.bind.v2.TODO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.ValidationException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @ClassName KickGroupServiceImpl
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/13 20:35
 */
@Service
@Slf4j
public class KickGroupServiceImpl implements KickGroupService {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private SessionMapper sessionMapper;
    @Autowired
    private UserSessionMapper userSessionMapper;


    @Override
    @Transactional
    public KickGroupMembersResponse kickGroupMembers(KickGroupMembersRequest request) {
        Long operatorId = request.getOperatorId();
        Long sessionId = Long.valueOf(request.getSessionId());
        List<Long> memberIds = request.getMemberIds();

        //验证操作者权限  只有群主或者管理员才能踢出群成员
        User operator = validateOperator(operatorId, String.valueOf(sessionId));

        //校验并收集需要踢出的成员  群主不能被提出/管理员不能被其他管理员踢出  踢出的人确定在群聊中
        List<UserSession> membersToKick = validateAndCollectMembers(sessionId, memberIds);

        // 执行踢人操作（删除对应的userSession记录）
        List<Long> successIds = performKick(membersToKick);

        return new KickGroupMembersResponse(successIds);
    }


    private List<Long> performKick(List<UserSession> membersToKick) {
        if (membersToKick==null ||membersToKick.isEmpty()){
            throw new GroupException(ErrorEnum.KICKED_NO_USER);
        }

        //提取出需要删除的userSessionId
        List<Long> userSessionIds = membersToKick.stream().map(UserSession::getId).collect(Collectors.toList());

        // 执行批量删除操作
        int deletedCount = userSessionMapper.deleteBatchIds(userSessionIds);
        if (deletedCount <= 0) {
            throw new GroupException(ErrorEnum.KICKED_NO_SUCCESS);
        }

        // 获取踢出的用户ID列表
        return membersToKick.stream()
                .map(UserSession::getUserId)
                .collect(Collectors.toList());
    }



    private List<UserSession> validateAndCollectMembers(Long sessionId, List<Long> memberIds) {
        QueryWrapper<UserSession> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("session_id",sessionId)
                .in("user_id",memberIds)
                .eq("status", SessionStatus.NORMAL.getValue());

        List<UserSession> userSessions = userSessionMapper.selectList(queryWrapper);
        // 检查所有 memberIds 是否都在群聊中
        Set<Long> effectiveMemberIdS = userSessions.stream().map(UserSession::getUserId).collect(Collectors.toSet());
        List<Long> notInGroupIds = memberIds.stream().filter(id -> !effectiveMemberIdS.contains(id)).collect(Collectors.toList());
        if (!notInGroupIds.isEmpty()) {
            throw new GroupException(ErrorEnum.KICKED_NOT_IN_GROUP.getCode(), ErrorEnum.KICKED_NOT_IN_GROUP.getMessage() + notInGroupIds);
        }

        // 校验每个被踢出成员的角色
        for (UserSession userSession : userSessions) {
            int role = userSession.getRole();
            if (role == UserRole.GROUP_OWNER.getValue()) {
                log.info("不能踢出群主: userId={}", userSession.getUserId());
                throw new GroupException(ErrorEnum.KICKED_IS_OWNER);
            }
            if (role == UserRole.GROUP_ADMIN.getValue()) {
                log.info("管理员不能踢出其他管理员: userId={}", userSession.getUserId());
                throw new GroupException(ErrorEnum.KICKED_IS_ADMIN);
            }
        }
        return userSessions;
    }



    private User validateOperator(Long operatorId, String sessionId) {
        User operator = userMapper.selectById(operatorId);
        if (operator == null) {
            throw new UserException(ErrorEnum.NO_USER_ERROR);
        }
        if (operator.getStatus() != UserStatus.NORMAL.getCode()) {
            throw new UserException(ErrorEnum.USER_STATUS_ERROR);
        }

        Session session = getSession(sessionId);

        // 确保会话类型为群聊
        if (session.getType() != SessionType.GROUP.getValue()) {
            throw new GroupException(ErrorEnum.NOT_GROUP);
        }

        // 检查操作者在群聊中的角色
        UserSession operatorSession = getUserSession(operatorId, sessionId);
        if (operatorSession == null) {
            throw new ServiceException("操作者不在该群聊中");
        }

        if (operatorSession.getRole() != UserRole.GROUP_OWNER.getValue() && operatorSession.getRole() != UserRole.GROUP_ADMIN.getValue()) {
            throw new ServiceException("操作者不是群主或管理员");
        }

        return operator;
    }



    /**
     * 根据 sessionId 获取会话信息。
     *
     * @param sessionId 群聊的 sessionId
     * @return 会话实体
     * @throws ServiceException 如果会话不存在或已删除
     */
    private Session getSession(String sessionId) {
        long sessionIdLong;
        try {
            sessionIdLong = Long.parseLong(sessionId);
        } catch (NumberFormatException e) {
            throw new ValidationException("无效的 sessionId 格式");
        }

        Session session = sessionMapper.selectById(sessionIdLong);
        if (session == null || session.getStatus() != 1) { // 假设 status=1 为正常
            throw new GroupException(ErrorEnum.GROUP_NOT_EXIST);
        }

        return session;
    }

    /**
     * 获取用户在特定会话中的 UserSession 信息。
     *
     * @param userId    用户 ID
     * @param sessionId 会话 ID
     * @return UserSession 实体
     */
    private UserSession getUserSession(Long userId, String sessionId) {
        long sessionIdLong;
        try {
            sessionIdLong = Long.parseLong(sessionId);
        } catch (NumberFormatException e) {
            throw new ValidationException("无效的 sessionId 格式");
        }

        QueryWrapper<UserSession> query = new QueryWrapper<>();
        query.eq("user_id", userId).eq("session_id", sessionIdLong).eq("status", SessionStatus.NORMAL.getValue());

        return  userSessionMapper.selectOne(query);
    }


}
