package com.shanyangcode.infinitechat.momentservice.data.deleteComment;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @ClassName DeleteCommentResponse
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/8 17:04
 */
@Data
@Accessors(chain = true)
public class DeleteCommentResponse {
    /**
     * 操作结果消息
     */
    private String message;
}
