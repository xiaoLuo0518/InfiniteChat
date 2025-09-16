package com.shanyangcode.infinitechat.realtimecommunicationservice.data.receiveNotification.newSession;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @ClassName NewSessionNotification
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/12 17:17
 */
@Data
@Accessors(chain = true)
public class NewSessionNotification {

    private String userId;

    private String sessionId;

    // 1 单聊，2 群聊
    private Integer sessionType;

    // 注意区分是申请者还是接受者名字
    private String sessionName;

    // 注意区分是申请者还是接受者头像
    private String avatar;
}
