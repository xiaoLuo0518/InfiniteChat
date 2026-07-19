package com.shanyangcode.infinitechat.contactservice.feign;

import com.shanyangcode.infinitechat.contactservice.data.addFriend.FriendApplicationNotification;
import com.shanyangcode.infinitechat.contactservice.dto.push.NewGroupSessionNotification;
import com.shanyangcode.infinitechat.contactservice.dto.push.NewSessionNotification;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.net.URI;

@FeignClient(name = "contactRtcPushClient", url = "http://localhost")
public interface RealtimeCommunicationFeignClient {

    @PostMapping("/api/v1/message/push/friendApplication/{receiverId}")
    void pushFriendApplication(URI baseUri,
                               @PathVariable("receiverId") Long receiverId,
                               @RequestBody FriendApplicationNotification notification);

    @PostMapping("/api/v1/message/push/newSession/{userId}")
    void pushNewSession(URI baseUri,
                        @PathVariable("userId") Long userId,
                        @RequestBody NewSessionNotification notification);

    @PostMapping("/api/v1/message/push/newGroupSession/{userId}")
    void pushNewGroupSession(URI baseUri,
                             @PathVariable("userId") Long userId,
                             @RequestBody NewGroupSessionNotification notification);
}
