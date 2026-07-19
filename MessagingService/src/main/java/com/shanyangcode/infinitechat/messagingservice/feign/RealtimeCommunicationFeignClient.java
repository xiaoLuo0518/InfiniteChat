package com.shanyangcode.infinitechat.messagingservice.feign;

import com.shanyangcode.infinitechat.messagingservice.data.sendMsg.AppMessage;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.net.URI;

@FeignClient(name = "messagingRtcClient", url = "http://localhost")
public interface RealtimeCommunicationFeignClient {

    @PostMapping("/api/v1/message/user")
    void sendMessage(URI baseUri, @RequestBody AppMessage message);
}
