package com.shanyangcode.infinitechat.contactservice.constants;

import lombok.Getter;

@Getter
public enum UserStatus {
    NORMAL(1, "正常"),DELETED(2, "删除");;

    private final int code;
    private final String message;

    UserStatus(int code, String message) {
        this.code = code;
        this.message = message;
    }


}
