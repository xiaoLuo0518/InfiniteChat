package com.shanyangcode.infinitechat.momentservice.data.createLike;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @ClassName CreateLikeResponse
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/4 10:38
 */
@Data
@Accessors(chain = true)
public class CreateLikeResponse {
    /**
     * 点赞ID
     */
    private Long likeId;
}