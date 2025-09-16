package com.shanyangcode.infinitechat.offlinedatastoreservice.data.offlineMessage.redPacket;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @ClassName RedPacketMessageBody
 * @Description
 * @Author XiaoLuo
 * @Date 2025/8/31 18:18
 */
@Data
@Accessors(chain = true)
public class RedPacketMessageBody {

    private String content;

    private String redPacketWrapperText;
}
