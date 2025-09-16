package com.shanyangcode.infinitechat.contactservice.data.modifyApply;

import lombok.Data;
import lombok.experimental.Accessors;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;

/**
 * @ClassName ModifyApplyRequsest
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/12 11:18
 */
@Data
@Accessors(chain = true)
public class ModifyApplyRequest {

    private Long userUuid;

    @NotNull(message = "申请 id 不能为空")
    private Long applyFriendId;

    private Integer status;
}