package com.shanyangcode.infinitechat.messagingservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shanyangcode.infinitechat.messagingservice.data.getRedPacket.RedPacketResponse;
import com.shanyangcode.infinitechat.messagingservice.data.receiveRedPacket.RedPacketUser;
import com.shanyangcode.infinitechat.messagingservice.model.RedPacket;
import com.shanyangcode.infinitechat.messagingservice.model.RedPacketReceive;

import java.util.List;

/**
 * @ClassName GetRedPacketService
 * @Description
 * @Author XiaoLuo
 * @Date 2025/8/21 13:18
 */
public interface GetRedPacketService extends IService<RedPacket> {
    //获取红包详情
    RedPacketResponse getRedPacketDetails(Long redPacketId, Integer pageNum, Integer pageSize);

    /**
     * 将领取记录转换为用户列表
     * @param receives 红包领取记录
     * @return 用户列表
     */
    List<RedPacketUser> convertToUserList(List<RedPacketReceive> receives);
}
