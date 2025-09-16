package com.shanyangcode.infinitechat.offlinedatastoreservice.data.offlineMessage;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @ClassName OfflineMessageResponse
 * @Description
 * @Author XiaoLuo
 * @Date 2025/8/30 11:56
 */
@Data
@Accessors(chain = true)
public class OfflineMessageResponse {
    private List<OfflineMessage> offlineMessages;
}