package com.shanyangcode.infinitechat.contactservice.data.modifyApply;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @ClassName ModifyApplyResponse
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/12 11:19
 */
@Data
@Accessors(chain = true)
public class ModifyApplyResponse {
    private String userId;

    private String sessionId;

    // 1 单聊，2 群聊
    private Integer sessionType;

    private String sessionName;

    private String avatar;
}