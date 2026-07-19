package com.shanyangcode.infinitechat.messagingservice.controller;

import com.shanyangcode.infinitechat.messagingservice.common.Result;
import com.shanyangcode.infinitechat.messagingservice.data.sendMsg.SendMsgRequest;
import com.shanyangcode.infinitechat.messagingservice.data.sendMsg.SendMsgResponse;
import com.shanyangcode.infinitechat.messagingservice.service.impl.MessageServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @ClassName ContactController
 * @Description
 * @Author XiaoLuo
 * @Date 2025/8/15 11:45
 */
@RestController
@RequestMapping("api/v1/")
@Slf4j
public class ContactController {
    @Autowired
    private MessageServiceImpl messageService;

    @PostMapping("chat/session")
    public Result<SendMsgResponse> sendMessage(@RequestHeader("X-User-Id") Long currentUserId,
                                               @RequestBody SendMsgRequest sendMsgRequest) {
        sendMsgRequest.setSendUserId(currentUserId);
        SendMsgResponse response = messageService.sendMessage(sendMsgRequest);
        return Result.OK(response);
    }

}
