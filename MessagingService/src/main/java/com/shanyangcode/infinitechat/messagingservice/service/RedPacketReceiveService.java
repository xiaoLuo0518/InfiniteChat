package com.shanyangcode.infinitechat.messagingservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shanyangcode.infinitechat.messagingservice.data.receiveRedPacket.ReceiveRedPacketRequest;
import com.shanyangcode.infinitechat.messagingservice.data.receiveRedPacket.ReceiveRedPacketResponse;
import com.shanyangcode.infinitechat.messagingservice.model.RedPacket;

public interface RedPacketReceiveService extends IService<RedPacket> {
    ReceiveRedPacketResponse receiveRedPacket(ReceiveRedPacketRequest request);
}
