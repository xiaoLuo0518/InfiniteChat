package com.shanyangcode.infinitechat.contactservice.data.blockFriend;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;

/**
 * @ClassName BlockFriendRequest
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/12 11:07
 */
@Data
@Accessors(chain = true)
public class BlockFriendRequest {
    @NotNull(message = "发起用户 uuid 不能为空")
    private Long userUuid;

    @NotNull(message = "目标用户 uuid 不能为空")
    private Long receiveUserUuid;
}