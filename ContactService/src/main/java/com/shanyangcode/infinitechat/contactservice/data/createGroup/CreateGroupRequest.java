package com.shanyangcode.infinitechat.contactservice.data.createGroup;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @ClassName CreateGroupRequest
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/13 10:14
 */
@Data
@Accessors(chain = true)
public class CreateGroupRequest {

    @NotNull(message = "群主id不能为空")
    private Long creatorId;

    @NotNull(message = "群成员不能为空")
    private List<Long> memberIds;
}
