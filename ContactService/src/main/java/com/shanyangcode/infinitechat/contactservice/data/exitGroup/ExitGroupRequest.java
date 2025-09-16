package com.shanyangcode.infinitechat.contactservice.data.exitGroup;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;

/**
 * @ClassName ExitGroupRequest
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/14 11:01
 */
@Data
@Accessors(chain = true)
public class ExitGroupRequest {

    /**
     * 会话ID
     */
    @NotNull(message = "sessionId不能为空")
    private Long sessionId;

    /**
     * 用户ID
     */
    @NotNull(message = "userId不能为空")
    private Long userId;
}
