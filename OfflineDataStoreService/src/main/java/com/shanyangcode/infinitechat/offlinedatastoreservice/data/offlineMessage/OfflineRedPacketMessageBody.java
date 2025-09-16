package com.shanyangcode.infinitechat.offlinedatastoreservice.data.offlineMessage;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @ClassName OfflineRedPacketMessageBody
 * @Description
 * @Author XiaoLuo
 * @Date 2025/8/30 17:56
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
public class OfflineRedPacketMessageBody extends OfflineMessageBody {
    private String redPacketWrapperText;
}