package com.shanyangcode.infinitechat.momentservice.model.vo;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @ClassName MomentCommentVO
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/7 20:28
 */
@Data
@Accessors(chain = true)
public class MomentCommentVO {

    //父评论的id
    private Long parentCommentId;

    //父评论的用户名
    private String parentUserName;

    //评论该朋友圈的用户名
    private String userName;

    //评论的内容
    private String comment;

    //朋友圈id
    private Long commentId;

}
