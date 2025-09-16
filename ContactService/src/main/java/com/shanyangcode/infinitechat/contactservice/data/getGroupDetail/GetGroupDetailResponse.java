package com.shanyangcode.infinitechat.contactservice.data.getGroupDetail;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @ClassName getGroupDetailResponse
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/14 10:39
 */
@Data
@AllArgsConstructor
@Accessors(chain = true)
public class GetGroupDetailResponse {
    private List<GroupMemberDTO> groupMembers;
    private int total;

    public GetGroupDetailResponse() {

    }
}
