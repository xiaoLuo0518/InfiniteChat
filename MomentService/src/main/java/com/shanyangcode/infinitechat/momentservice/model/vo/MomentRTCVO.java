package com.shanyangcode.infinitechat.momentservice.model.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName MomentRTCVO
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/2 10:56
 */
@Data
@Accessors(chain = true)
public class MomentRTCVO implements Serializable {

    private List<Long> receiveUserIds;

    private Integer noticeType;

    private String avatar;

    private Integer total;
}
