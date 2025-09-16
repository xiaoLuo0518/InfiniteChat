package com.shanyangcode.infinitechat.messagingservice.data.receiveRedPacket;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * @ClassName ReceiveRedPacketResponse
 * @Description
 * @Author XiaoLuo
 * @Date 2025/8/20 21:31
 */
@Data
@AllArgsConstructor
@Accessors(chain = true)
public class ReceiveRedPacketResponse {
    private BigDecimal receivedAmount;
    private Integer status;
}