package com.shanyangcode.infinitechat.momentservice.data.getMomentList;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @ClassName MomentLikeVO
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/9 09:45
 */
@Data
@Accessors(chain = true)
public class MomentLikeVO implements Serializable {
    private Long likeId;

    private Long momentId;

    private Long userId;

    private String userName;

    private String userAvatar;
}
