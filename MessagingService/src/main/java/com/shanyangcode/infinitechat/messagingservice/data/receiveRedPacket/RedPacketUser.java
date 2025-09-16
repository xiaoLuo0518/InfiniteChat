package com.shanyangcode.infinitechat.messagingservice.data.receiveRedPacket;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * @ClassName RedPacketUser
 * @Description
 * @Author XiaoLuo
 * @Date 2025/8/21 13:25
 */
@Data
@AllArgsConstructor
@Accessors(chain = true)
public class RedPacketUser {
    private String userName;

    private String avatar;

    private String receivedAt;

    private BigDecimal amount;

    public RedPacketUser() {

    }
}
