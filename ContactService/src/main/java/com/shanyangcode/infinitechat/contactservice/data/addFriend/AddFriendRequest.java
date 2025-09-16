package com.shanyangcode.infinitechat.contactservice.data.addFriend;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @ClassName AddFriendRequest
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/10 11:17
 */
@Data
@Accessors(chain = true)
public class AddFriendRequest {
    private String msg;
}
