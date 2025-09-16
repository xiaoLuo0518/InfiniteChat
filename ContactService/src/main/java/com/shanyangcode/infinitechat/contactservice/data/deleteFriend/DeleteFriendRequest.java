package com.shanyangcode.infinitechat.contactservice.data.deleteFriend;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;

/**
 * @ClassName DeleteFriendRequest
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/11 17:22
 */
@Data
@Accessors(chain = true)
public class DeleteFriendRequest {

    @NotNull(message = "发起用户 uuid 不能为空")
    private Long userUuid;

    @NotNull(message = "目标用户 uuid 不能为空")
    private Long receiveUserUuid;
}
