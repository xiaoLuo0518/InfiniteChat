package com.shanyangcode.infinitechat.realtimecommunicationservice.data.receiveNotification.newGroupSession;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @ClassName NewGroupSessionNotification
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/13 11:38
 */
@Data
@Accessors(chain = true)
public class NewGroupSessionNotification {

    private String creatorId;

    private String sessionId;

    // 1 单聊，2 群聊
    private Integer sessionType;

    private String sessionName;

    private String avatar;
}
