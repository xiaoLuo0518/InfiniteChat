package com.shanyangcode.infinitechat.momentservice.data.getMomentList;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * @ClassName MomentCommentVO
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/9 10:37
 */

@Data
@Accessors(chain = true)
public class MomentCommentVO{
    private Long commentId;

    private Long momentId;

    private Long userId;

    private String userName;

    private Long parentCommentId;

    private String comment;

    private Date createTime;

    private Date updateTime;
}
