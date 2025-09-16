package com.shanyangcode.infinitechat.messagingservice.data.receiveRedPacket;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @ClassName ReceiveRedPacketRequest
 * @Description
 * @Author XiaoLuo
 * @Date 2025/8/20 21:30
 */
@Data
@Accessors(chain = true)
public class ReceiveRedPacketRequest {
    private Long userId;
    private Long redPacketId;
}