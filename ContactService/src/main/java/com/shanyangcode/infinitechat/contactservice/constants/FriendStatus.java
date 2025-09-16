package com.shanyangcode.infinitechat.contactservice.constants;

/**
 * @ClassName FriendStatus
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/13 19:45
 */
/**
 * 好友状态枚举
 */
public enum FriendStatus {
    NORMAL(1, "好友"),
    BLACKLISTED(2, "拉黑"),
    DELETED(3, "删除");

    private final int value;
    private final String description;

    FriendStatus(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public int getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }
}