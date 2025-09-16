package com.shanyangcode.infinitechat.messagingservice.util;

import com.shanyangcode.infinitechat.messagingservice.constants.RedPacketConstants;
import com.shanyangcode.infinitechat.messagingservice.service.impl.RedPacketServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Service;

/**
 * @ClassName RedPacketExpireListener
 * @Description
 * @Author XiaoLuo
 * @Date 2025/8/22 10:44
 */
@Service
@Slf4j
public class RedPacketExpireListener implements MessageListener {

    private final RedPacketServiceImpl redPacketService;

    @Autowired
    public RedPacketExpireListener(RedPacketServiceImpl redPacketService) {
        this.redPacketService = redPacketService;
    }


    @Override
    public void onMessage(@NotNull Message message, byte[] pattern) {
        String expireKey = message.toString();
        log.info("得到过期的key:{}", expireKey);
        if (expireKey.startsWith(RedPacketConstants.RED_PACKET_KEY_PREFIX.getValue())) {
            String subString = expireKey.substring(RedPacketConstants.RED_PACKET_KEY_PREFIX.getValue().length());
            long redPacketId = Long.parseLong(subString);
            log.info("红包id:{}", redPacketId);

            try{
                redPacketService.handlerExpiredRedPacked(redPacketId);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }


    }
}
