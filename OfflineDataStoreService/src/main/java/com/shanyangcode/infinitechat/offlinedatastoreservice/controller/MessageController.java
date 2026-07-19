package com.shanyangcode.infinitechat.offlinedatastoreservice.controller;

import com.shanyangcode.infinitechat.offlinedatastoreservice.common.Result;
import com.shanyangcode.infinitechat.offlinedatastoreservice.data.offlineMessage.OfflineMessageRequest;
import com.shanyangcode.infinitechat.offlinedatastoreservice.data.offlineMessage.OfflineMessageResponse;
import com.shanyangcode.infinitechat.offlinedatastoreservice.service.impl.MessageServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * @ClassName MessageController
 * @Description
 * @Author XiaoLuo
 * @Date 2025/8/30 17:46
 */
@RestController
@Slf4j
@RequestMapping("api/v1/offline")
public class MessageController {
    @Autowired
    private MessageServiceImpl messageService;

    @PostMapping("/getOfflineMessage")
    public Result<OfflineMessageResponse> getOfflineMessage(@RequestHeader("X-User-Id") Long currentUserId,
                                                            @Valid @RequestBody OfflineMessageRequest offlineMessageRequest) {
        offlineMessageRequest.setUserId(currentUserId);
        OfflineMessageResponse offlineMessage = messageService.getOfflineMessage(offlineMessageRequest);
        return Result.ok(offlineMessage);
    }
}
