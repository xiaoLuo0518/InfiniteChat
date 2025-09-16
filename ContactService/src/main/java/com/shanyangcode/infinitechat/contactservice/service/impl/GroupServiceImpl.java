package com.shanyangcode.infinitechat.contactservice.service.impl;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shanyangcode.infinitechat.contactservice.constants.*;
import com.shanyangcode.infinitechat.contactservice.data.getGroupDetail.GetGroupDetailRequest;
import com.shanyangcode.infinitechat.contactservice.data.getGroupDetail.GetGroupDetailResponse;
import com.shanyangcode.infinitechat.contactservice.data.getGroupDetail.GroupMemberDTO;
import com.shanyangcode.infinitechat.contactservice.data.inviteGroup.InviteGroupRequest;
import com.shanyangcode.infinitechat.contactservice.data.inviteGroup.InviteGroupResponse;
import com.shanyangcode.infinitechat.contactservice.dto.push.NewGroupSessionNotification;
import com.shanyangcode.infinitechat.contactservice.exception.GroupException;
import com.shanyangcode.infinitechat.contactservice.exception.ServiceException;
import com.shanyangcode.infinitechat.contactservice.exception.UserException;
import com.shanyangcode.infinitechat.contactservice.mapper.FriendMapper;
import com.shanyangcode.infinitechat.contactservice.mapper.SessionMapper;
import com.shanyangcode.infinitechat.contactservice.mapper.UserMapper;
import com.shanyangcode.infinitechat.contactservice.mapper.UserSessionMapper;
import com.shanyangcode.infinitechat.contactservice.model.Friend;
import com.shanyangcode.infinitechat.contactservice.model.Session;
import com.shanyangcode.infinitechat.contactservice.model.User;
import com.shanyangcode.infinitechat.contactservice.model.UserSession;
import com.shanyangcode.infinitechat.contactservice.service.GroupService;
import com.shanyangcode.infinitechat.contactservice.service.PushService;
import com.shanyangcode.infinitechat.contactservice.service.UserSessionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName GroupServiceImpl
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/13 19:25
 */
@Service
@Slf4j
public class GroupServiceImpl extends ServiceImpl<UserSessionMapper, UserSession> implements GroupService {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private SessionMapper sessionMapper;
    @Autowired
    private UserSessionMapper userSessionMapper;
    @Autowired
    private UserSessionService userSessionService;
    @Autowired
    private FriendMapper friendMapper;
    @Autowired
    private PushService pushService;

    private final Snowflake snowflake;

    public GroupServiceImpl() {
        this.snowflake = IdUtil.getSnowflake(
                Integer.parseInt(ConfigEnum.WORKED_ID.getValue()),
                Integer.parseInt(ConfigEnum.DATACENTER_ID.getValue())
        );
    }

    @Override
    @Transactional
    public InviteGroupResponse inviteGroup(InviteGroupRequest request) {
        Long sessionId = request.getSessionId();
        Long inviterId = request.getInviteUserId();
        List<Long> inviteeIds = request.getInvitedUserIdS();

        Session session = sessionMapper.selectById(sessionId);

        validateParameters(session, inviterId, inviteeIds);

        // 准备成功和失败列表
        List<Long> successIds = new ArrayList<>();
        List<Long> failedIds = new ArrayList<>();

        //验证好友关系并获取有效好友的id
        Set<Long> effectiveFriendIds = getEffectiveFriendIds(inviterId, inviteeIds, failedIds, sessionId);

        // 构建推送新群会话消息
        NewGroupSessionNotification notification = buildNewGroupSessionNotification(inviterId, sessionId, session);

        // 插入新成员并推送通知
        processInvitees(effectiveFriendIds, sessionId, successIds, failedIds, notification);

        return new InviteGroupResponse().setSuccessIds(successIds).setFailedIds(failedIds);
    }

    @Override
    public GetGroupDetailResponse getGroupDetail(GetGroupDetailRequest request) {
        Long sessionId = request.getSessionId();
        List<GroupMemberDTO> groupMemberDTOS = new ArrayList<>();

        QueryWrapper<UserSession> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("session_id", sessionId);

        List<UserSession> userSessions = userSessionMapper.selectList(queryWrapper);
        Set<Long> userIds = userSessions.stream().map(UserSession::getUserId).collect(Collectors.toSet());

        Map<Long, User> userInfo = getUserInfo(userIds);

        for (Long id : userIds) {
            GroupMemberDTO groupMemberDTO = new GroupMemberDTO();
            User user = userInfo.get(id);
            if (user == null) {
                log.warn("userId={} 在 user 表中不存在", id);
                continue;
            }

            groupMemberDTO.setUserId(user.getUserId())
                    .setUserName(user.getUserName())
                    .setAvatar(user.getAvatar());

            groupMemberDTOS.add(groupMemberDTO);
        }
        GetGroupDetailResponse getGroupDetailResponse = new GetGroupDetailResponse();
        getGroupDetailResponse.setGroupMembers(groupMemberDTOS).setTotal(userIds.size());

        return getGroupDetailResponse;
    }


    private Map<Long, User> getUserInfo(Set<Long> userIds) {
        QueryWrapper<User> userQueryWrapper = new QueryWrapper<>();
        userQueryWrapper.in("user_id", userIds);
        List<User> users = userMapper.selectList(userQueryWrapper);

        HashMap<Long, User> userInfo = new HashMap<>();
        for (User u : users) {
            userInfo.put(u.getUserId(), u);
        }

        return userInfo;
    }

    private void processInvitees(Set<Long> effectiveFriendIds, Long sessionId, List<Long> successIds, List<Long> failedIds, NewGroupSessionNotification notification) {
        // 准备批处理所需的集合
        List<UserSession> validUserSessions = new ArrayList<>();
        Map<Long, UserSession> validInviteeMap = new HashMap<>();

        // 第一步：为有效邀请者创建UserSession
        for (Long inviteeId : effectiveFriendIds) {
            UserSession userSession = createUserSession(inviteeId, sessionId);
            validUserSessions.add(userSession);
            validInviteeMap.put(inviteeId, userSession);
        }
        // 第二步：如果有有效用户要添加，执行批量插入
        if (!validUserSessions.isEmpty()) {
            try {
                // 使用MyBatis Plus批量插入以提高性能
                boolean batchResult = userSessionService.saveBatch(validUserSessions);
                if (batchResult) {
                    // 处理成功插入的用户
                    for (Long inviteeId : validInviteeMap.keySet()) {
                        successIds.add(inviteeId);
                        try {
                            // 向每个成功邀请的用户推送通知
                            pushService.pushInviteGroupSession(inviteeId, notification);
                        } catch (Exception e) {
                            // 记录推送错误，但仍将用户视为添加成功
                            log.error("向用户ID {} 推送群聊通知失败", inviteeId, e);
                        }
                    }
                } else {
                    // 处理批量插入失败的情况
                    failedIds.addAll(validInviteeMap.keySet());
                    log.error("批量插入用户到群聊失败, 受影响用户数: {}", validInviteeMap.size());
                }
            } catch (Exception e) {
                // 处理批量插入异常
                failedIds.addAll(validInviteeMap.keySet());
                log.error("批量插入用户到群聊异常, 受影响用户数: {}", validInviteeMap.size(), e);
                throw e;
            }
        }

    }

    /**
     * 创建用户会话对象
     * @param userId    用户ID
     * @param sessionId 会话ID
     * @return 用户会话对象
     */
    private UserSession createUserSession(Long userId, Long sessionId) {
        Date now = new Date();
        return new UserSession()
                .setId(snowflake.nextId())
                .setUserId(userId)
                .setSessionId(sessionId)
                .setRole(UserRole.GROUP_MEMBER.getValue())
                .setStatus(UserStatus.NORMAL.getCode())
                .setCreatedAt(now)
                .setUpdatedAt(now);
    }


    //获取已经在群聊中的userId
    private Set<Long> getAlreadyInGroupIds(Long sessionId, List<Long> inviteeIds) {
        QueryWrapper<UserSession> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("session_id", sessionId)
                .in("user_id", inviteeIds)
                .eq("status", UserStatus.NORMAL.getCode());
        List<UserSession> userSessions = userSessionMapper.selectList(queryWrapper);
        return userSessions.stream().map(UserSession::getUserId).collect(Collectors.toSet());
    }


    //构建消息通知的实体
    private NewGroupSessionNotification buildNewGroupSessionNotification(Long inviterId, Long sessionId, Session session) {
        String inviterIdStr = String.valueOf(inviterId);
        String sessionIdStr = String.valueOf(sessionId);
        String sessionName = session.getName();
        String sessionAvatarUrl = ConfigEnum.GROUP_AVATAR_URL.getValue();

        return new NewGroupSessionNotification(
                inviterIdStr,
                sessionIdStr,
                SessionType.GROUP.getValue(),
                sessionName,
                sessionAvatarUrl
        );
    }


    //inviteeIds不一定全部是有效的  要找到那些确实是好友关系且用户状态正常的id   //还需要验证邀请的人是否已经在群里
    private Set<Long> getEffectiveFriendIds(Long inviterId, List<Long> inviteeIds, List<Long> failedIds, Long sessionId) {
        // 如果inviteeIds为空，直接返回空集合
        if (inviteeIds == null || inviteeIds.isEmpty()) {
            return new HashSet<>();
        }

        Set<Long> effectiveFriendIds = new HashSet<>();

        QueryWrapper<Friend> friendQueryWrapper = new QueryWrapper<>();
        friendQueryWrapper.eq("user_id", inviterId)
                .in("friend_id", inviteeIds)
                .eq("status", FriendStatus.NORMAL.getValue());
        //从朋友表中找出inviteId与inviteeIds的确是好友关系的那些人
        List<Friend> friends = friendMapper.selectList(friendQueryWrapper);
        if (friends.isEmpty()){
            log.error("被邀请人不是好友关系");
            throw new ServiceException("被邀请人不是好友关系");
        }

        //找出已经在群聊中的id
        QueryWrapper<UserSession> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("session_id", sessionId).eq("status", SessionStatus.NORMAL.getValue());
        List<UserSession> userSessions = userSessionMapper.selectList(queryWrapper);
        List<Long> alreadyInGroupIds = userSessions.stream().map(UserSession::getUserId).collect(Collectors.toList());


        //提取出list
        Set<Long> friendIdList = friends.stream().map(Friend::getFriendId).collect(Collectors.toSet());

        List<User> users = userMapper.selectBatchIds(friendIdList);
        Map<Long, Integer> userInfo = new HashMap<>();
        for (User user : users) {
            userInfo.put(user.getUserId(), user.getStatus());
        }

        for (Long invitedId : inviteeIds) {
            if (friendIdList.contains(invitedId) && userInfo.get(invitedId) == UserStatus.NORMAL.getCode() && !alreadyInGroupIds.contains(invitedId)) {
                effectiveFriendIds.add(invitedId);
            } else {
                failedIds.add(invitedId);
            }
        }
        return effectiveFriendIds;
    }


    /**
     * 校验请求参数的合法性
     *
     * @param session    群聊会话
     * @param inviterId  邀请者用户ID
     * @param inviteeIds 被邀请者用户ID列表
     * @throws ServiceException 参数校验失败时抛出异常
     */
    private void validateParameters(Session session, Long inviterId, List<Long> inviteeIds) throws ServiceException {
        // 校验群聊会话是否存在且类型为群聊
        if (session == null || session.getStatus() != UserStatus.NORMAL.getCode()
                || session.getType() != SessionType.GROUP.getValue()) {
            throw new ServiceException("群聊会话不存在或状态不正常");
        }

        // 校验邀请者是否存在且状态正常
        User inviter = userMapper.selectById(inviterId);
        if (inviter == null) {
            throw new UserException(ErrorEnum.NO_USER_ERROR);
        }
        if (inviter.getStatus() != UserStatus.NORMAL.getCode()) {
            throw new UserException(ErrorEnum.USER_STATUS_ERROR);
        }

        // 校验邀请者在群聊中的角色是否为群主或管理员
        UserSession inviterSession = getUserSession(inviterId, session.getId());
        if (inviterSession == null) {
            throw new GroupException(ErrorEnum.GROUP_INVITER_NOT_IN_GROUP);
        }

        if (!isInviterHasPermission(inviterSession.getRole())) {
            throw new GroupException(ErrorEnum.GROUP_INVITER_NO_PERMISSION);
        }

        // 校验被邀请者列表不能为空
        if (inviteeIds == null || inviteeIds.isEmpty()) {
            throw new GroupException(ErrorEnum.GROUP_INVITEE_LIST_EMPTY);
        }
    }

    /**
     * 判断邀请者是否具有邀请权限
     *
     * @param role 用户角色
     * @return 是否具有权限
     */
    private boolean isInviterHasPermission(int role) {
        return role == UserRole.GROUP_OWNER.getValue() || role == UserRole.GROUP_ADMIN.getValue();
    }

    private UserSession getUserSession(Long inviterId, Long sessionId) {
        QueryWrapper<UserSession> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", inviterId)
                .eq("session_id", sessionId)
                .eq("status", UserStatus.NORMAL.getCode());
        ;
        return userSessionService.getOne(queryWrapper);
    }

}
