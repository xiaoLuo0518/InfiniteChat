package com.shanyangcode.infinitechat.contactservice.data.getGroupDetail;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @ClassName GroupMemberDTO
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/14 10:39
 */
@Data
@Accessors(chain = true)
public class GroupMemberDTO {
    private Long userId;
    private String avatar;
    private String userName;
}
