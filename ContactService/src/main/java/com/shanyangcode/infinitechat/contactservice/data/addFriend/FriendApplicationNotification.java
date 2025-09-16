package com.shanyangcode.infinitechat.contactservice.data.addFriend;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * @ClassName FriendApplicationNotification
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/10 19:01
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class FriendApplicationNotification {
    private String applyUserName;
    private Long applyId;
}
