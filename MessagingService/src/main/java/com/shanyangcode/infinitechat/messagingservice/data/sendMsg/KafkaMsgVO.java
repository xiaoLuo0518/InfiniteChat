package com.shanyangcode.infinitechat.messagingservice.data.sendMsg;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * @ClassName KafkaMsgVO
 * @Description
 * @Author XiaoLuo
 * @Date 2025/8/31 16:55
 */
@Data
@Accessors(chain = true)
public class KafkaMsgVO {

    protected Long messageId;

    protected Long sendUserId;

    protected Long sessionId;

    protected Integer type;

    protected Object body;

    protected String messageUuid;

    protected Integer sessionType;

    protected Date createAt;


}
