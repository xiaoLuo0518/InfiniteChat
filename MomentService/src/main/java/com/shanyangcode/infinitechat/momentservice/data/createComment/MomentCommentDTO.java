package com.shanyangcode.infinitechat.momentservice.data.createComment;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * @ClassName MomentCommentDTO
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/7 20:04
 */
@Data
@Accessors(chain = true)
public class MomentCommentDTO {
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotNull(message = "评论内容不能为空")
    private String comment;

    private Long parentCommentId;
}
