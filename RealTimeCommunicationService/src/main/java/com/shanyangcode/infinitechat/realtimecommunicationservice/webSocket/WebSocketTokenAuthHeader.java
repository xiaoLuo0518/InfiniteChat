package com.shanyangcode.infinitechat.realtimecommunicationservice.webSocket;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http.FullHttpRequest;

import java.util.Optional;

/**
 * @ClassName WebSocketTokenAuthHeader
 * @Description
 * @Author XiaoLuo
 * @Date 2025/7/29 21:15
 */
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

            // 用户身份不再由客户端声明，而是在握手完成后通过 Sa-Token 解析。
            NettyUtils.setAttr(ctx.channel(), NettyUtils.TOKEN, token);

            ctx.pipeline().remove(this);
            ctx.fireChannelRead(httpRequest);

        } else {
            ctx.fireChannelRead(msg);
        }
    }
}
