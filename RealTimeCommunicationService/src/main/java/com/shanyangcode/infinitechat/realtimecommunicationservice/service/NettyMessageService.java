package com.shanyangcode.infinitechat.realtimecommunicationservice.service;

import com.shanyangcode.infinitechat.realtimecommunicationservice.data.receiveNotification.friendApply.FriendApplicationNotification;
import com.shanyangcode.infinitechat.realtimecommunicationservice.data.receiveNotification.moment.PushMomentRequest;
import com.shanyangcode.infinitechat.realtimecommunicationservice.data.receiveNotification.newGroupSession.NewGroupSessionNotification;
import com.shanyangcode.infinitechat.realtimecommunicationservice.data.receiveNotification.newSession.NewSessionNotification;

public interface NettyMessageService {
    void sendMomentNotification(PushMomentRequest momentNotification);

    void sendFriendApplyNotification(FriendApplicationNotification pushFriendApplyRequest, Long receiverId);

    void sendNewSessionNotification(String userId, NewSessionNotification notification);

    void sendNewGroupSessionNotification(NewGroupSessionNotification notification, String userId);
}
