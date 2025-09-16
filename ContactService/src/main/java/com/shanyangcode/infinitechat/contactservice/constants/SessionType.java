package com.shanyangcode.infinitechat.contactservice.constants;

/**
 * @ClassName SessionType
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/12 16:44
 */
public enum SessionType {
    // 单聊
    SINGLE(1),

    //群聊
    GROUP(2);
    private int value;

    SessionType(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
