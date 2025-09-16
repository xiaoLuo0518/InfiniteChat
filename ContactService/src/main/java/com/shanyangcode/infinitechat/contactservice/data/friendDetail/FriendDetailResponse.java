package com.shanyangcode.infinitechat.contactservice.data.friendDetail;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @ClassName FriendDetailResponse
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/12 17:24
 */
@Data
@Accessors(chain = true)
public class FriendDetailResponse {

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