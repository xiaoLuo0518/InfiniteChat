package com.shanyangcode.infinitechat.offlinedatastoreservice.data.offlineMessage;

import lombok.Data;

import java.util.List;

/**
 * @ClassName OfflineMessage
 * @Description
 * @Author XiaoLuo
 * @Date 2025/8/30 17:54
 */
@Data
public class OfflineMessage {
    private Long total;

    private String sessionId;

    private String sessionName;

    private String sessionAvatar;

    private Integer sessionType;

    private List<OfflineMessageDetail> offlineMessageDetails;
}

