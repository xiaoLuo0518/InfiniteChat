package com.shanyangcode.infinitechat.offlinedatastoreservice.data.offlineMessage;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName OfflineMessageBody
 * @Description
 * @Author XiaoLuo
 * @Date 2025/8/30 17:56
 */
@Data
public class OfflineMessageBody implements Serializable {
    private String content;

    private String createdAt;

    private String replyId;
}
