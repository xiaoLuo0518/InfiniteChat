package com.shanyangcode.infinitechat.contactservice.data.getGroupDetail;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;

/**
 * @ClassName getGroupDetailRequest
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/14 10:37
 */
@Data
@Accessors(chain = true)
public class GetGroupDetailRequest {
    @NotNull(message = "sessionId不能为空")
    private Long sessionId;
}
