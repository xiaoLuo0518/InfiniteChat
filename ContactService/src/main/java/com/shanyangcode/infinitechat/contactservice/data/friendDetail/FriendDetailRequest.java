package com.shanyangcode.infinitechat.contactservice.data.friendDetail;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;

/**
 * @ClassName FriendDetailRequest
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/12 17:24
 */
@Data
@Accessors(chain = true)
public class FriendDetailRequest {

    @NotNull(message = "发起者 uuid 不能为空")
    private Long userUuid;

    @NotNull(message = "好友 uuid 不能为空")
    private Long friendUuid;
}