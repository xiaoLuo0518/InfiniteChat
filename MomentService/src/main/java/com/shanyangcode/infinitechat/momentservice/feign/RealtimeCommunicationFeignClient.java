package com.shanyangcode.infinitechat.momentservice.feign;

import com.shanyangcode.infinitechat.momentservice.model.vo.MomentRTCVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.net.URI;

@FeignClient(name = "momentRtcPushClient", url = "http://localhost")
public interface RealtimeCommunicationFeignClient {

    @PostMapping("/api/v1/message/push/moment")
    void pushMoment(URI baseUri, @RequestBody MomentRTCVO notification);
}
