package com.shanyangcode.infinitechat.contactservice.data.getApply;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;

/**
 * @ClassName getApplyList
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/11 10:24
 */
@Data
@Accessors(chain = true)
public class ApplyListRequest {
    private Long userUuid;

    private int pageNum;

    private int pageSize;

    private String key;
}
