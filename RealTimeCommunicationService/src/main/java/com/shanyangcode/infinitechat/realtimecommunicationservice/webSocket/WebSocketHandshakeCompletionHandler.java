package com.shanyangcode.infinitechat.realtimecommunicationservice.webSocket;

import com.shanyangcode.infinitechat.realtimecommunicationservice.constants.UserConstants;
import io.netty.channel.Channel;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import io.netty.handler.codec.http.HttpResponse;
import io.netty.handler.codec.http.HttpResponseStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.net.InetAddress;

/**
 * Marks a user online only after the HTTP 101 handshake response is written.
 */
@Slf4j
public class WebSocketHandshakeCompletionHandler extends ChannelDuplexHandler {

    private final StringRedisTemplate redisTemplate;

    public WebSocketHandshakeCompletionHandler(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
        boolean switchingProtocols = msg instanceof HttpResponse
                && HttpResponseStatus.SWITCHING_PROTOCOLS.equals(((HttpResponse) msg).status());

        if (switchingProtocols) {
            promise.addListener(future -> {
                if (future.isSuccess()) {
                    registerOnline(ctx);
                } else {
                    log.error("WebSocket 握手响应发送失败: {}", ctx.channel().remoteAddress(), future.cause());
                }
            });
        }
        ctx.write(msg, promise);
    }

    private void registerOnline(ChannelHandlerContext ctx) {
        String userId = NettyUtils.getAttr(ctx.channel(), NettyUtils.UID);
        if (userId == null) {
            log.warn("WebSocket 握手完成但缺少认证用户，关闭连接: {}", ctx.channel().remoteAddress());
            ctx.close();
            return;
        }

        try {
            ChannelManager.addChannelUser(ctx.channel(), userId);
            Channel oldChannel = ChannelManager.addUserChannel(userId, ctx.channel());
            redisTemplate.opsForValue().set(
                    UserConstants.USER_SESSION + userId,
                    InetAddress.getLocalHost().getHostAddress()
            );

            if (oldChannel != null && oldChannel != ctx.channel()) {
                ChannelManager.removeChannelUser(oldChannel);
                oldChannel.close();
            }
            log.info("WebSocket 握手完成并登记在线，用户id:{}, 客户端地址:{}",
                    userId, ctx.channel().remoteAddress());
        } catch (Exception e) {
            log.error("WebSocket 在线登记失败，用户id:{}", userId, e);
            ctx.close();
        }
    }
}
