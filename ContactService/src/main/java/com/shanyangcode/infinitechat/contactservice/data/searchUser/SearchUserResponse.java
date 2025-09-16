package com.shanyangcode.infinitechat.contactservice.data.searchUser;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @ClassName SearchUserResponse
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/9 20:17
 */
@Data
@Accessors(chain = true)
public class SearchUserResponse {
    private String userUuid;

    private String nickname;

    private String avatar;

    private String email;

    private String phone;

    private String signature;

    private Integer gender;

    private Integer status;

    private String sessionId;
}