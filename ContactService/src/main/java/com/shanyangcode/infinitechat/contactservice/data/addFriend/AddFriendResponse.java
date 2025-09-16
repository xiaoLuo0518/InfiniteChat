package com.shanyangcode.infinitechat.contactservice.data.addFriend;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * @ClassName AddFriendResponse
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/10 11:17
 */
@Data
@Accessors(chain = true)
public class AddFriendResponse {
    private boolean success;
    private String message;
}