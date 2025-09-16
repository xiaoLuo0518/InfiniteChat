package com.shanyangcode.infinitechat.offlinedatastoreservice.data.offlineMessage;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * @ClassName KafkaMsgVO
 * @Description
 * @Author XiaoLuo
 * @Date 2025/8/31 18:10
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
