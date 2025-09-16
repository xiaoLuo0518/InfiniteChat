package com.shanyangcode.infinitechat.contactservice.data.createGroup;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @ClassName CreateGroupResponse
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/13 10:14
 */
@Data
@Accessors(chain = true)
public class CreateGroupResponse {

    private String sessionId;

    private String sessionName;

    private Integer sessionType;

    private String avatar;

    private String creatorId;

    private List<Long> failedMemberIds;
}
