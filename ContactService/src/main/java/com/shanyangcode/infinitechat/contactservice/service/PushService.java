package com.shanyangcode.infinitechat.contactservice.service;

import com.shanyangcode.infinitechat.contactservice.data.addFriend.FriendApplicationNotification;
import com.shanyangcode.infinitechat.contactservice.dto.push.NewGroupSessionNotification;
import com.shanyangcode.infinitechat.contactservice.dto.push.NewSessionNotification;

import java.util.List;

/**
 * @ClassName PushService
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/10 20:49
 */
public interface PushService {
    /**
     * 推送好友申请
     *
     * @param userId
     * @param notification
     * @throws Exception
     */
    public void pushNewApply(Long userId, FriendApplicationNotification notification) throws Exception;


    //好友申请申通过了，推送好友新的会话通知
    void pushNewSession(Long applicantId, NewSessionNotification newSessionNotification);

    //推送群聊创建通知
    void pushNewGroupSession(Long memberId,NewGroupSessionNotification notification);

    //推送群聊邀请通知
    void pushInviteGroupSession(Long inviteeId, NewGroupSessionNotification notification);
}
