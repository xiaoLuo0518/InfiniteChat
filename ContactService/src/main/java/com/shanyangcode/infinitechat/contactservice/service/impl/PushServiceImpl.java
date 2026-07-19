package com.shanyangcode.infinitechat.contactservice.service.impl;

import com.shanyangcode.infinitechat.contactservice.data.addFriend.FriendApplicationNotification;
import com.shanyangcode.infinitechat.contactservice.dto.push.NewGroupSessionNotification;
import com.shanyangcode.infinitechat.contactservice.dto.push.NewSessionNotification;
import com.shanyangcode.infinitechat.contactservice.feign.RealtimeCommunicationFeignClient;
import com.shanyangcode.infinitechat.contactservice.service.PushService;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.function.Consumer;

/**
 * @ClassName PushService
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/10 20:49
 */
@Service
@Slf4j
public class PushServiceImpl implements PushService {

    private final StringRedisTemplate redisTemplate;

    private final RealtimeCommunicationFeignClient realtimeCommunicationFeignClient;

    @Autowired
    public PushServiceImpl(StringRedisTemplate redisTemplate,
                           RealtimeCommunicationFeignClient realtimeCommunicationFeignClient) {
        this.redisTemplate = redisTemplate;
        this.realtimeCommunicationFeignClient = realtimeCommunicationFeignClient;
    }


    @Override
    public void pushNewApply(Long userId, FriendApplicationNotification notification) throws Exception {
        pushNotification(userId, baseUri ->
                realtimeCommunicationFeignClient.pushFriendApplication(baseUri, userId, notification));
    }

    @Override
    public void pushNewSession(Long applicantId, NewSessionNotification newSessionNotification) {
        pushNotification(applicantId, baseUri ->
                realtimeCommunicationFeignClient.pushNewSession(baseUri, applicantId, newSessionNotification));
    }

    @Override
    public void pushNewGroupSession(Long memberId, NewGroupSessionNotification notification) {
        pushNotification(memberId, baseUri ->
                realtimeCommunicationFeignClient.pushNewGroupSession(baseUri, memberId, notification));
    }

    @Override
    public void pushInviteGroupSession(Long inviteeId, NewGroupSessionNotification notification) {
        pushNotification(inviteeId, baseUri ->
                realtimeCommunicationFeignClient.pushNewGroupSession(baseUri, inviteeId, notification));
    }

    /**
     * 通用的推送通知方法
     *
     * @param receiverId   接收用户ID
     * @param sender Feign 调用
     */
    private void pushNotification(Long receiverId, Consumer<URI> sender) {
        String nettyServerIP = redisTemplate.opsForValue().get("user:session:" + receiverId.toString());
        if (nettyServerIP != null) {
            try {
                sender.accept(URI.create("http://" + nettyServerIP + ":8083"));
                log.info("成功推送消息给用户ID: {}", receiverId);
            } catch (FeignException e) {
                log.error("推送消息失败，用户ID: {}, HTTP状态: {}", receiverId, e.status(), e);
                throw new RuntimeException(e);
            }
        } else {
            log.info("用户已下线，推送好友申请消息失败");
        }
    }


}
