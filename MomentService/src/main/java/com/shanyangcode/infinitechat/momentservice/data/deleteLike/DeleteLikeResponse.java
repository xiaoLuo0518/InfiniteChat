package com.shanyangcode.infinitechat.momentservice.data.deleteLike;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @ClassName deleteLikeResponse
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/8 16:33
 */
@Data
@Accessors(chain = true)
public class DeleteLikeResponse {
    /**
     * 操作结果消息
     */
    private String message;
}