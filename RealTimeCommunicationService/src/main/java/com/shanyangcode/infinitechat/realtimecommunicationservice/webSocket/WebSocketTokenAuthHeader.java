package com.shanyangcode.infinitechat.realtimecommunicationservice.webSocket;

import cn.dev33.satoken.stp.StpUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.QueryStringDecoder;
import io.netty.util.ReferenceCountUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

/**
 * @ClassName WebSocketTokenAuthHeader
 * @Description
 * @Author XiaoLuo
 * @Date 2025/7/29 21:15
 */
@Slf4j
public class WebSocketTokenAuthHeader extends ChannelInboundHandlerAdapter {

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (msg instanceof FullHttpRequest) {
            FullHttpRequest httpRequest = (FullHttpRequest) msg;

            String authorization = Optional.ofNullable(httpRequest.headers().get("Authorization"))
                    .map(CharSequence::toString)
                    .orElse("");
            String token = authorization.startsWith("Bearer ")
                    ? authorization.substring("Bearer ".length()).trim()
                    : Optional.ofNullable(httpRequest.headers().get("token"))
                    .map(CharSequence::toString)
                    .orElse("");

            // 浏览器原生 WebSocket API 无法设置 Authorization 请求头，允许本地前端
            // 在握手 URL 中携带 token。生产环境建议替换为短时有效的 WebSocket ticket。
            if (token.isEmpty()) {
                QueryStringDecoder decoder = new QueryStringDecoder(httpRequest.uri());
                token = decoder.parameters().getOrDefault("token", java.util.Collections.emptyList())
                        .stream()
                        .findFirst()
                        .orElse("");
            }

            String userId = resolveUserId(token);
            if (userId == null) {
                log.warn("WebSocket Token 无效，拒绝连接: {}", ctx.channel().remoteAddress());
                ReferenceCountUtil.release(httpRequest);
                ctx.close();
                return;
            }

            NettyUtils.setAttr(ctx.channel(), NettyUtils.TOKEN, token);
            NettyUtils.setAttr(ctx.channel(), NettyUtils.UID, userId);
            log.info("WebSocket 用户认证成功，等待协议升级，用户id:{}", userId);

            ctx.fireChannelRead(httpRequest);

        } else {
            ctx.fireChannelRead(msg);
        }
    }

    private String resolveUserId(String token) {
        if (token == null || token.trim().isEmpty()) {
            return null;
        }
        try {
            Object loginId = StpUtil.getLoginIdByToken(token);
            return loginId == null ? null : loginId.toString();
        } catch (Exception e) {
            log.error("WebSocket Token 解析失败", e);
            return null;
        }
    }
}
