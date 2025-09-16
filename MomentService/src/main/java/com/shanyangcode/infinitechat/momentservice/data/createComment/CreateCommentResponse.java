package com.shanyangcode.infinitechat.momentservice.data.createComment;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @ClassName CreateCommentResponse
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/7 20:07
 */
@Data
@Accessors(chain = true)
public class CreateCommentResponse {
    //父评论的id
    private Long parentCommentId;

    //父评论的用户
    private String parentUserName;

    //该朋友圈的用户名
    private String userName;

    //评论的内容
    private String comment;

    //朋友圈id
    private Long commentId;
}
