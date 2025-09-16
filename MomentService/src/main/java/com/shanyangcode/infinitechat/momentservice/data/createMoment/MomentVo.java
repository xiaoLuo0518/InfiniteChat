package com.shanyangcode.infinitechat.momentservice.data.createMoment;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @ClassName MomentVo
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/1 11:00
 */
@Data
@Accessors(chain = true)
public class MomentVo {
    private Long momentId;
    private Long userId;
    private String text;
    private List<String> mediaUrl;
}
