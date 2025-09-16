package com.shanyangcode.infinitechat.contactservice.data.searchUser;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;


/**
 * @ClassName SearchUserRequest
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/9 20:16
 */
@Data
@Accessors(chain = true)
public class SearchUserRequest {
    @NotNull(message = "发起人不能为空")
    private Long userUuid;

    @NotNull(message = "手机号不能为空")
    private String phone;
}
