package com.shanyangcode.infinitechat.contactservice.service.impl;

import com.alibaba.fastjson.JSON;
import com.shanyangcode.infinitechat.contactservice.constants.ConfigEnum;
import com.shanyangcode.infinitechat.contactservice.constants.UrlEnum;
import com.shanyangcode.infinitechat.contactservice.data.addFriend.FriendApplicationNotification;
import com.shanyangcode.infinitechat.contactservice.dto.push.NewGroupSessionNotification;
import com.shanyangcode.infinitechat.contactservice.dto.push.NewSessionNotification;
import com.shanyangcode.infinitechat.contactservice.service.PushService;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;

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

    private final OkHttpClient okHttpClient;

    @Autowired
    public PushServiceImpl(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.okHttpClient = new OkHttpClient();
    }


    @Override
    public void pushNewApply(Long userId, FriendApplicationNotification notification) throws Exception {
        String urlEndpoint = UrlEnum.PUSH_NEW_APPLY.getUrl();
        pushNotification(userId, notification, urlEndpoint);
    }

    @Override
    public void pushNewSession(Long applicantId, NewSessionNotification newSessionNotification) {
        String urlEndpoint = UrlEnum.PUSH_NEW_SESSION.getUrl();
        pushNotification(applicantId, newSessionNotification, urlEndpoint);
    }

    @Override
    public void pushNewGroupSession(Long memberId, NewGroupSessionNotification notification) {
        String urlEndpoint = UrlEnum.PUSH_NEW_GROUP_SESSION.getUrl();
        pushNotification(memberId, notification, urlEndpoint);
    }

    @Override
    public void pushInviteGroupSession(Long inviteeId, NewGroupSessionNotification notification) {
        String urlEndpoint = UrlEnum.PUSH_NEW_GROUP_SESSION.getUrl();
        pushNotification(inviteeId, notification, urlEndpoint);
    }

    /**
     * 通用的推送通知方法
     *
     * @param receiverId   接收用户ID
     * @param notification 通知对象
     * @param urlEndpoint  URL端点
     * @throws Exception
     */
    private void pushNotification(Long receiverId, Object notification, String urlEndpoint) {
        String nettyServerIP = redisTemplate.opsForValue().get("user:session:" + receiverId.toString());
        if (nettyServerIP != null) {
            //验证token
            String token_key = "user:token:" + receiverId;
            String token = redisTemplate.opsForValue().get(token_key);
            if (token == null) {
                log.error("用户token为空，无法发送消息给用户id：{}", receiverId);

            }
            //可以找到receiverId对应的长连接服务器地址
            String requestBodyJson = JSON.toJSONString(notification);
            MediaType mediaType = MediaType.get(ConfigEnum.MEDIA_TYPE.getValue());
            RequestBody requestBody = RequestBody.create(mediaType, requestBodyJson);

            //构建request请求
            Request request = new Request.Builder()
                    .url("http://" + nettyServerIP + ":8083" + urlEndpoint + receiverId)
                    .post(requestBody)
                    .build();

            try (Response response = okHttpClient.newCall(request).execute();) {
                if (!response.isSuccessful()) {
                    log.error("推送消息失败，用户ID: {}, 响应码: {}, 响应消息: {}", receiverId, response.code(), response.message());
                    // 根据需求，可以选择是否抛出异常或执行其他逻辑
                } else {
                    log.info("成功推送消息给用户ID: {}", receiverId);
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }


        } else {
            // 用户已下线，处理逻辑
            log.info("用户已下线，推送好友申请消息失败");
            // 根据需求，可以选择是否抛出异常或执行其他逻辑
            // throw new ServiceException(offlineLogMsg);
        }
    }


}
