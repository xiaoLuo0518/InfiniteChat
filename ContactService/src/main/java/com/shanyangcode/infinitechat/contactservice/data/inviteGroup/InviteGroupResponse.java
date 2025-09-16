package com.shanyangcode.infinitechat.contactservice.data.inviteGroup;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @ClassName InviteGroupResponse
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/13 19:22
 */
@Data
@Accessors(chain = true)
public class InviteGroupResponse {
    private List<Long> successIds;

    private List<Long> failedIds;

}
