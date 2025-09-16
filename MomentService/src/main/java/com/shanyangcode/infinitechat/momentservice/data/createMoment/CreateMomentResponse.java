package com.shanyangcode.infinitechat.momentservice.data.createMoment;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @ClassName CreateMomentResponse
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/1 10:05
 */
@Data
@Accessors(chain = true)
public class CreateMomentResponse {
    private Long momentId;

    private Long userId;

    private String text;

    private List<String> mediaUrls;
}