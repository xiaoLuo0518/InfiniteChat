package com.shanyangcode.infinitechat.momentservice.data.getMomentList;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.List;

/**
 * @ClassName MomentVO
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/9 09:41
 */
@Data
@Accessors(chain = true)
public class MomentVO{
    private Long momentId;

    private Long userId;

    private String userName;

    private String userAvatar;

    private String text;

    private List<String> mediaUrl;

    private Date createTime;

    private Date updateTime;

    private Date deleteTime;
}