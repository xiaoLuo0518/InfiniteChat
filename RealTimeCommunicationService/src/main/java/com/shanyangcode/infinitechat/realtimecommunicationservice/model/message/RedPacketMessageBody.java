package com.shanyangcode.infinitechat.realtimecommunicationservice.model.message;

import lombok.Data;

/**
 * @ClassName RedpacketMessageBody
 * @Description
 * @Author XiaoLuo
 * @Date 2025/8/31 19:20
 */
@Data
public class RedPacketMessageBody {
    private String content;

    private String redPacketWrapperText;
}
