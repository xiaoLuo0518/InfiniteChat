package com.shanyangcode.infinitechat.contactservice.service.impl;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shanyangcode.infinitechat.contactservice.constants.*;
import com.shanyangcode.infinitechat.contactservice.data.createGroup.CreateGroupRequest;
import com.shanyangcode.infinitechat.contactservice.data.createGroup.CreateGroupResponse;
import com.shanyangcode.infinitechat.contactservice.data.inviteGroup.InviteGroupRequest;
import com.shanyangcode.infinitechat.contactservice.data.inviteGroup.InviteGroupResponse;
import com.shanyangcode.infinitechat.contactservice.dto.push.NewGroupSessionNotification;
import com.shanyangcode.infinitechat.contactservice.exception.DatabaseException;
import com.shanyangcode.infinitechat.contactservice.exception.GroupException;
import com.shanyangcode.infinitechat.contactservice.exception.UserException;
import com.shanyangcode.infinitechat.contactservice.mapper.UserMapper;
import com.shanyangcode.infinitechat.contactservice.mapper.UserSessionMapper;
import com.shanyangcode.infinitechat.contactservice.model.Session;
import com.shanyangcode.infinitechat.contactservice.model.User;
import com.shanyangcode.infinitechat.contactservice.model.UserSession;
import com.shanyangcode.infinitechat.contactservice.service.PushService;
import com.shanyangcode.infinitechat.contactservice.service.SessionService;
import com.shanyangcode.infinitechat.contactservice.mapper.SessionMapper;
import com.shanyangcode.infinitechat.contactservice.service.UserService;
import com.shanyangcode.infinitechat.contactservice.service.UserSessionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author 雒勇涛
 * @description 针对表【session(会话表)】的数据库操作Service实现
 * @createDate 2025-09-12 10:29:52
 */
@Service
@Slf4j
public class SessionServiceImpl extends ServiceImpl<SessionMapper, Session> implements SessionService {

    @Autowired
    private UserService userService;
    private final Snowflake snowflake;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private SessionMapper sessionMapper;
    @Autowired
    private UserSessionMapper userSessionMapper;
    @Autowired
    private PushService pushService;
    @Autowired
    private UserSessionService userSessionService;


    public SessionServiceImpl() {
        this.snowflake = IdUtil.getSnowflake(
                Integer.parseInt(ConfigEnum.DATACENTER_ID.getValue()),
                Integer.parseInt(ConfigEnum.WORKED_ID.getValue())
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CreateGroupResponse createGroup(CreateGroupRequest request) {
        Long createId = request.getCreatorId();
        List<Long> memberIds = request.getMemberIds();
        List<Long> failedMemberIds = new ArrayList<>();

        //确认创建者用户存在且状态正常
        User creatorUser = validateCreateUser(createId);

        //生成sessionId
        Long sessionId = snowflake.nextId();

        //生成群名称
        String groupName = generateGroupName(createId, memberIds);

        //插入session表
        createSession(sessionId, groupName);

        //插入userSession表 --创建者
        insertUserSession(createId, sessionId);

        //构建推送新群会话消息
        NewGroupSessionNotification notification = createNewGroupSessionNotification(createId, sessionId, groupName);

        //推送并插入userSession表 --群成员
        insertOtherMemberUserSession(sessionId, memberIds);
        pushNewGroupNotification(memberIds, notification, failedMemberIds);


        CreateGroupResponse createGroupResponse = new CreateGroupResponse();
        createGroupResponse.setSessionId(String.valueOf(sessionId))
                .setCreatorId(String.valueOf(createId))
                .setSessionName(groupName)
                .setAvatar(ConfigEnum.GROUP_AVATAR_URL.getValue())
                .setSessionType(SessionType.GROUP.getValue())
                .setFailedMemberIds(failedMemberIds);
        return createGroupResponse;
    }


    private void insertOtherMemberUserSession(Long sessionId, List<Long> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return;
        }
        // 1. 批量构建UserSession对象
        List<UserSession> userSessions = new ArrayList<>(memberIds.size());
        for (Long memberId : memberIds) {
            UserSession userSession = new UserSession();
            userSession.setId(snowflake.nextId())
                    .setSessionId(sessionId)
                    .setUserId(memberId)
                    .setRole(UserRole.GROUP_MEMBER.getValue())
                    .setStatus(UserStatus.NORMAL.getCode());
            userSessions.add(userSession);
        }
        try {
            // 使用MyBatis Plus的批量保存方法
            userSessionService.saveBatch(userSessions);
        } catch (Exception e) {
            log.error("批量插入用户会话关系失败，sessionId: {}，错误：{}", sessionId, e.getMessage());
            throw new GroupException(ErrorEnum.GROUP_INSERT_ERROR);
        }
    }

    private void pushNewGroupNotification(List<Long> memberIds, NewGroupSessionNotification notification, List<Long> failedMemberIds) {
        for (Long memberId : memberIds) {
            try {
                pushService.pushNewGroupSession(memberId, notification);
            } catch (Exception e) {
                failedMemberIds.add(memberId);
                log.error("推送群聊会话失败，成员ID {}，错误信息：{}", memberId, e.getMessage());
            }
        }
    }

    private NewGroupSessionNotification createNewGroupSessionNotification(Long createId, Long sessionId, String groupName) {
        NewGroupSessionNotification notification = new NewGroupSessionNotification();
        notification.setSessionId(String.valueOf(sessionId))
                .setSessionName(groupName)
                .setSessionType(SessionType.GROUP.getValue())
                .setAvatar(ConfigEnum.GROUP_AVATAR_URL.getValue())
                .setCreatorId(String.valueOf(createId));

        return notification;
    }

    private void insertUserSession(Long createId, Long sessionId) {
        UserSession userSession = new UserSession();
        userSession.setSessionId(snowflake.nextId());
        userSession.setUserId(createId);
        userSession.setSessionId(sessionId);
        userSession.setRole(UserRole.GROUP_OWNER.getValue());
        userSession.setStatus(SessionStatus.NORMAL.getValue());
        userSession.setCreatedAt(new Date());

        int insert = userSessionMapper.insert(userSession);
        if (insert < 1) {
            throw new DatabaseException("userSession插入群主失败");
        }
    }

    private void createSession(Long sessionId, String groupName) {
        Session session = new Session();
        session.setId(sessionId);
        session.setType(SessionType.GROUP.getValue());
        session.setName(groupName);
        session.setStatus(SessionStatus.NORMAL.getValue());
        session.setCreatedAt(new Date());
        int insert = sessionMapper.insert(session);
        if (insert < 1) {
            throw new DatabaseException("创建session记录失败");
        }
    }

    /**
     * 生成群名称，最多16个字符
     * @param creatorId 创建者用户ID
     * @param memberIds 成员用户ID列表
     * @return 群名称
     */
    private String generateGroupName(Long creatorId, List<Long> memberIds) {
        StringBuilder groupNameBuilder = new StringBuilder();
        List<Long> allMemberIds = new ArrayList<>(memberIds);
        //在list的头部插入一个元素 原有位置及之后的元素全部后移一位
        allMemberIds.add(0, creatorId); // 确保群主 ID 在首位

        log.info(allMemberIds.toString());

        List<User> users = userMapper.selectBatchIds(allMemberIds);

        Map<Long, User> userMap = users.stream()
                .collect(Collectors.toMap(User::getUserId, user -> user));

        for (Long memberId : allMemberIds) {
            User user = userMap.get(memberId);
            if (user != null) {
                if (groupNameBuilder.length() > 0) {
                    groupNameBuilder.append("、");
                }
                groupNameBuilder.append(user.getUserName());
                if (groupNameBuilder.length() >= 16) {
                    groupNameBuilder.setLength(16);
                    break;
                }
            }
        }
        return groupNameBuilder.toString();
    }

    private User validateCreateUser(Long createId) {
        User creatorUser = userService.getById(createId);
        if (creatorUser == null || creatorUser.getStatus() != UserStatus.NORMAL.getCode()) {
            throw new UserException("用户不正常");
        }
        return creatorUser;
    }
}




