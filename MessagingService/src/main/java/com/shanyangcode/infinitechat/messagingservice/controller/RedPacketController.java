package com.shanyangcode.infinitechat.messagingservice.controller;

import com.shanyangcode.infinitechat.messagingservice.common.Result;
import com.shanyangcode.infinitechat.messagingservice.data.getRedPacket.RedPacketResponse;
import com.shanyangcode.infinitechat.messagingservice.data.receiveRedPacket.ReceiveRedPacketRequest;
import com.shanyangcode.infinitechat.messagingservice.data.receiveRedPacket.ReceiveRedPacketResponse;
import com.shanyangcode.infinitechat.messagingservice.data.sendRedPacket.SendRedPacketRequest;
import com.shanyangcode.infinitechat.messagingservice.data.sendRedPacket.SendRedPacketResponse;
import com.shanyangcode.infinitechat.messagingservice.service.RedPacketReceiveService;
import com.shanyangcode.infinitechat.messagingservice.service.impl.GetRedPacketServiceImpl;
import com.shanyangcode.infinitechat.messagingservice.service.impl.RedPacketServiceImpl;
import com.shanyangcode.infinitechat.messagingservice.util.annotation.PreventDuplicateSubmit;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @ClassName RedPacketController
 * @Description
 * @Author XiaoLuo
 * @Date 2025/8/19 18:25
 */

@RestController
@RequestMapping("api/v1/chat/redPacket")
public class RedPacketController {

    private final RedPacketServiceImpl redPacketService;
    private final RedPacketReceiveService redPacketReceiveService;
    private final GetRedPacketServiceImpl getRedPacketService;

    @Autowired
    public RedPacketController(RedPacketServiceImpl redPacketService, RedPacketReceiveService redPacketReceiveService, GetRedPacketServiceImpl getRedPacketService) {
        this.redPacketService = redPacketService;
        this.redPacketReceiveService = redPacketReceiveService;
        this.getRedPacketService = getRedPacketService;
    }

    @PostMapping("/send")
    @PreventDuplicateSubmit //防止重复提交
    @SneakyThrows
    public Result<SendRedPacketResponse> sendRedPacket(@RequestHeader("X-User-Id") Long currentUserId,
                                                       @RequestBody SendRedPacketRequest sendRedPacketRequest) {
        sendRedPacketRequest.setSendUserId(currentUserId);
        SendRedPacketResponse redPacketResponse = redPacketService.sendRedPacket(sendRedPacketRequest);
        return Result.OK(redPacketResponse);
    }

    @PostMapping("/receive")
    @PreventDuplicateSubmit //防止重复提交
    public Result<ReceiveRedPacketResponse> receiveRedPacket(@RequestHeader("X-User-Id") Long currentUserId,
                                                             @RequestBody ReceiveRedPacketRequest request) {
        request.setUserId(currentUserId);
        ReceiveRedPacketResponse receiveRedPacketResponse = redPacketReceiveService.receiveRedPacket(request);
        return Result.OK(receiveRedPacketResponse);
    }

    @GetMapping("/{redPacketId}")
    public Result<RedPacketResponse> getPacket(@PathVariable Long redPacketId,
                                               @RequestParam(defaultValue = "1") Integer pageNum,
                                               @RequestParam(defaultValue = "10") Integer pageSize) {
        RedPacketResponse redPacketResponse = getRedPacketService.getRedPacketDetails(redPacketId, pageNum, pageSize);
        return Result.OK(redPacketResponse);
    }


}
