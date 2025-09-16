package com.shanyangcode.infinitechat.contactservice.data.getApply;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @ClassName ApplyListResponse
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/11 10:25
 */
@Data
@Accessors(chain = true)
public class ApplyListResponse {
    private long total;

    private List<ApplyFriendVO> data;
}