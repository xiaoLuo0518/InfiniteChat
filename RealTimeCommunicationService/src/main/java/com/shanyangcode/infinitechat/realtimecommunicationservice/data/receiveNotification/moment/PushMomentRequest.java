package com.shanyangcode.infinitechat.realtimecommunicationservice.data.receiveNotification.moment;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @ClassName MomentNotification
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/4 09:58
 */
@Data
@Accessors(chain = true)
public class PushMomentRequest {
    private List<Long> receiveUserIds;

    private Integer noticeType;

    private String avatar;

    private Integer total;
}