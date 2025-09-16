package com.shanyangcode.infinitechat.realtimecommunicationservice.data.receiveNotification.friendApply;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @ClassName FriendApplicationNotification
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/10 21:26
 */
@Data
@Accessors(chain = true)
public class FriendApplicationNotification {
    private Long applyId;
    private String applyUserName;
}
