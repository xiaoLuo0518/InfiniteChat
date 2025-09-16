package com.shanyangcode.infinitechat.contactservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.shanyangcode.infinitechat.contactservice.constants.ErrorEnum;
import com.shanyangcode.infinitechat.contactservice.constants.UserStatus;
import com.shanyangcode.infinitechat.contactservice.data.exitGroup.ExitGroupRequest;
import com.shanyangcode.infinitechat.contactservice.data.exitGroup.ExitGroupResponse;
import com.shanyangcode.infinitechat.contactservice.exception.GroupException;
import com.shanyangcode.infinitechat.contactservice.exception.UserException;
import com.shanyangcode.infinitechat.contactservice.mapper.SessionMapper;
import com.shanyangcode.infinitechat.contactservice.mapper.UserMapper;
import com.shanyangcode.infinitechat.contactservice.mapper.UserSessionMapper;
import com.shanyangcode.infinitechat.contactservice.model.Session;
import com.shanyangcode.infinitechat.contactservice.model.User;
import com.shanyangcode.infinitechat.contactservice.model.UserSession;
import com.shanyangcode.infinitechat.contactservice.service.ExitGroupService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

import static com.shanyangcode.infinitechat.contactservice.constants.FriendServiceConstants.SESSION_TYPE_GROUP;

/**
 * @ClassName ExitGroupService
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/14 11:03
 */
@Service
@Slf4j
public class ExitGroupServiceImpl implements ExitGroupService {
    private static final Integer USER_SESSION_STATUS_NORMAL = 1;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private SessionMapper sessionMapper;
    @Autowired
    private UserSessionMapper userSessionMapper;

    @Override
    public ExitGroupResponse exitGroup(ExitGroupRequest request) {
        Long sessionId = request.getSessionId();
        Long userId = request.getUserId();

        // 参数校验
        validateUser(userId);
        validateSession(sessionId);
        validateUserInGroup(userId, sessionId);

        // 删除用户与群聊的关联记录
        ExitGroupResponse response = new ExitGroupResponse();
        response.setSuccess(deleteUserSession(userId, sessionId));
        return response;

    }

    private boolean deleteUserSession(Long userId, Long sessionId) {
        int delete = userSessionMapper.delete(
                new QueryWrapper<UserSession>()
                        .eq("user_id", userId)
                        .eq("session_id", sessionId)
                        .eq("status", USER_SESSION_STATUS_NORMAL)
        );

        return delete == 1;
    }

    /**
     * 校验用户是否在群聊中
     *
     * @param userId    用户ID
     * @param sessionId 会话ID
     */
    private void validateUserInGroup(Long userId, Long sessionId) {
        UserSession userSession = userSessionMapper.selectOne(
                new QueryWrapper<UserSession>()
                        .eq("user_id", userId)
                        .eq("session_id", sessionId)
                        .eq("status", USER_SESSION_STATUS_NORMAL)
        );
        if (userSession == null) {
            throw new GroupException(ErrorEnum.GROUP_USER_NOT_IN_GROUP);
        }
    }

    /**
     * 校验会话是否为群聊且存在
     *
     * @param sessionId 会话ID
     */
    private void validateSession(Long sessionId) {
        Session session = sessionMapper.selectById(sessionId);
        if (session == null || session.getType() != SESSION_TYPE_GROUP || !Objects.equals(session.getStatus(), USER_SESSION_STATUS_NORMAL)) {
            throw new GroupException(ErrorEnum.GROUP_NOT_EXIST);
        }
    }

    /**
     * 校验用户是否存在且状态正常
     *
     * @param userId 用户ID
     */
    private void validateUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new UserException(ErrorEnum.NO_USER_ERROR);
        }
        if (user.getStatus() != UserStatus.NORMAL.getCode()) {
            throw new UserException(ErrorEnum.USER_STATUS_ERROR);
        }
    }
}
