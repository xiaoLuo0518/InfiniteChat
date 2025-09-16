package com.shanyangcode.infinitechat.offlinedatastoreservice.consumer;

import com.shanyangcode.infinitechat.offlinedatastoreservice.service.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import com.shanyangcode.infinitechat.offlinedatastoreservice.constant.kafka.KafkaConstants;
import org.springframework.stereotype.Service;


/**
 * @ClassName MessageConsumer
 * @Description
 * @Author XiaoLuo
 * @Date 2025/8/29 19:33
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class MessageConsumer {

    @Autowired
    private final MessageService messageService;


    @KafkaListener(topics = KafkaConstants.topic, groupId = KafkaConstants.ConsumerGroupId)
    public void listen(String message) {
        messageService.saveOfflineMessage(message);
    }
}
