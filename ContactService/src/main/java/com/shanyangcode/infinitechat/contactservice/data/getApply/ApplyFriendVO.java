package com.shanyangcode.infinitechat.contactservice.data.getApply;

import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * @ClassName ApplyFriendVO
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/11 16:27
 */
@Data
@Accessors(chain = true)
public class ApplyFriendVO {
    /** 好友申请主键，客户端处理申请时必须回传。 */
    private String applyFriendId;

    private String userUuid;

    private String nickname;

    private String avatar;

    private String msg;

    private Integer status;

    private Date time;

    /**
     * 是否是接受者。1 是，0 否
     */
    private Integer isReceiver;
}
