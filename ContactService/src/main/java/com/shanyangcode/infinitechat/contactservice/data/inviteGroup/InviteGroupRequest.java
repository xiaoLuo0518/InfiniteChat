package com.shanyangcode.infinitechat.contactservice.data.inviteGroup;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @ClassName InviteGroupRequest
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/13 19:20
 */
@Data
@Accessors(chain = true)
public class InviteGroupRequest {
    @NotNull(message = "邀请发起者Id不能为空")
    private Long inviteUserId;
    @NotNull(message = "会话sessionId不能为空")
    private Long sessionId;
    @NotNull(message = "被邀请人不能为空")
    private List<Long> invitedUserIdS;

}
