package com.shanyangcode.infinitechat.realtimecommunicationservice.controller;

import com.shanyangcode.infinitechat.realtimecommunicationservice.common.Result;
import com.shanyangcode.infinitechat.realtimecommunicationservice.data.receiveNotification.friendApply.FriendApplicationNotification;
import com.shanyangcode.infinitechat.realtimecommunicationservice.data.receiveNotification.moment.PushMomentRequest;
import com.shanyangcode.infinitechat.realtimecommunicationservice.data.receiveNotification.moment.PushMomentResponse;
import com.shanyangcode.infinitechat.realtimecommunicationservice.data.receiveNotification.newGroupSession.NewGroupSessionNotification;
import com.shanyangcode.infinitechat.realtimecommunicationservice.data.receiveNotification.newSession.NewSessionNotification;
import com.shanyangcode.infinitechat.realtimecommunicationservice.service.NettyMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @ClassName PushController
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/4 09:56
 */
@RestController
@Slf4j
@RequestMapping("api/v1/message/push")
public class PushController {

    private final NettyMessageService nettyMessageService;

    @Autowired
    public PushController(NettyMessageService nettyMessageService) {
        this.nettyMessageService = nettyMessageService;
    }

    @PostMapping("moment")
    public Result<?> receiveMomentNotice(@RequestBody PushMomentRequest pushMomentRequest) {
        nettyMessageService.sendMomentNotification(pushMomentRequest);
        return Result.OK(null);
    }

    @PostMapping("friendApplication/{receiverId}")
    public Result<?> receiveFriendApplyNotice(@PathVariable Long receiverId,@RequestBody FriendApplicationNotification pushFriendApplyRequest) {
        nettyMessageService.sendFriendApplyNotification(pushFriendApplyRequest,receiverId);
        return Result.OK("Friend application notification pushed.");
    }

    @PostMapping("/newSession/{userId}")
    public Result<?> pushNewSession(
            @PathVariable("userId") String userId,
            @RequestBody NewSessionNotification notification
    ) {
        nettyMessageService.sendNewSessionNotification(userId,notification);
        return Result.OK("New session notification pushed.");
    }

    @PostMapping("/newGroupSession/{userId}")
    public Result<?> pushNewGroupSession(
            @PathVariable("userId") String userId,
            @RequestBody NewGroupSessionNotification notification
    ) {
        nettyMessageService.sendNewGroupSessionNotification(notification, userId);
        return Result.OK("New Group session notification pushed.");
    }

}
