package com.shanyangcode.infinitechat.momentservice.data.createComment;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;

/**
 * @ClassName CreateCommentRequest
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/7 20:03
 */
@Data
@Accessors(chain = true)
public class CreateCommentRequest {
    @NotNull(message = "朋友圈ID不能为空")
    private Long momentId;
    private MomentCommentDTO momentCommentDTO;
}
