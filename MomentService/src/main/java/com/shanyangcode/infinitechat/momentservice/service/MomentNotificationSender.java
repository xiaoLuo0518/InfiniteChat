package com.shanyangcode.infinitechat.momentservice.service;

import com.alibaba.fastjson.JSON;
import com.shanyangcode.infinitechat.momentservice.cosntant.ErrorEnum;
import com.shanyangcode.infinitechat.momentservice.exception.MessageSendFailureException;
import com.shanyangcode.infinitechat.momentservice.exception.ServiceUnavailableException;
import com.shanyangcode.infinitechat.momentservice.feign.RealtimeCommunicationFeignClient;
import com.shanyangcode.infinitechat.momentservice.model.vo.MomentRTCVO;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class MomentNotificationSender {

    private final DiscoveryClient discoveryClient;
    private final RealtimeCommunicationFeignClient realtimeCommunicationFeignClient;

    public void sendNotification(MomentRTCVO notificationData) {
        List<ServiceInstance> instances = discoveryClient.getInstances("RealTimeCommunicationService");
        if (instances.isEmpty()) {
            log.error("没有可用的 RealTimeCommunicationService 实例");
            throw new ServiceUnavailableException();
        }

        for (ServiceInstance instance : instances) {
            try {
                realtimeCommunicationFeignClient.pushMoment(instance.getUri(), notificationData);
                log.debug("成功向 {} 发送朋友圈通知", instance.getUri());
            } catch (FeignException e) {
                log.error("向 {} 发送朋友圈通知失败，HTTP状态: {}", instance.getUri(), e.status());
                throw new MessageSendFailureException(
                        ErrorEnum.MESSAGE_SEND_FAILURE,
                        JSON.toJSONString(notificationData),
                        e
                );
            }
        }
    }
}
