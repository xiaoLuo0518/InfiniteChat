package com.shanyangcode.infinitechat.momentservice.data.deleteMoment;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @ClassName DeleteMomentResponse
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/8 21:46
 */
@Data
@Accessors(chain = true)
public class DeleteMomentResponse {
    /**
     * 操作结果消息
     */
    private String message;
}