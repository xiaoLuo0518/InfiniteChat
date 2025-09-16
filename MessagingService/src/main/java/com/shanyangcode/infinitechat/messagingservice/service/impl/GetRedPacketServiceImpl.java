package com.shanyangcode.infinitechat.messagingservice.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shanyangcode.infinitechat.messagingservice.data.getRedPacket.RedPacketResponse;
import com.shanyangcode.infinitechat.messagingservice.data.receiveRedPacket.RedPacketUser;
import com.shanyangcode.infinitechat.messagingservice.exception.ServiceException;
import com.shanyangcode.infinitechat.messagingservice.mapper.RedPacketMapper;
import com.shanyangcode.infinitechat.messagingservice.mapper.RedPacketReceiveMapper;
import com.shanyangcode.infinitechat.messagingservice.mapper.UserMapper;
import com.shanyangcode.infinitechat.messagingservice.model.RedPacket;
import com.shanyangcode.infinitechat.messagingservice.model.RedPacketReceive;
import com.shanyangcode.infinitechat.messagingservice.model.User;
import com.shanyangcode.infinitechat.messagingservice.service.GetRedPacketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName GetRedPacketServiceImpl
 * @Description
 * @Author XiaoLuo
 * @Date 2025/8/21 13:19
 */
@Service
public class GetRedPacketServiceImpl extends ServiceImpl<RedPacketMapper, RedPacket> implements GetRedPacketService {
    private final RedPacketReceiveMapper redPacketReceiveMapper;
    private final UserMapper userMapper;

    @Autowired
    public GetRedPacketServiceImpl(RedPacketReceiveMapper redPacketReceiveMapper, UserMapper userMapper) {
        this.redPacketReceiveMapper = redPacketReceiveMapper;
        this.userMapper = userMapper;
    }

    /**
     * 获取红包详细信息，包括领取记录
     *
     * @param redPacketId 红包ID
     * @param pageNum     页码
     * @param pageSize    每页大小
     * @return 红包详情响应
     */
    @Override
    public RedPacketResponse getRedPacketDetails(Long redPacketId, Integer pageNum, Integer pageSize) {
        RedPacket redPacket = this.getById(redPacketId);
        if (redPacket == null) {
            throw new ServiceException("红包不存在");
        }
        List<RedPacketReceive> receives = redPacketReceiveMapper.selectByRedPacketId(redPacketId, (pageNum - 1) * pageSize, pageSize);
        List<RedPacketUser> userList = convertToUserList(receives);

        User sendUser = userMapper.selectById(redPacket.getSenderId());

        return new RedPacketResponse()
                .setList(userList)
                .setSenderName(sendUser.getUserName())
                .setSenderAvatar(sendUser.getAvatar())
                .setRedPacketWrapperText(redPacket.getRedPacketWrapperText())
                .setTotalAmount(redPacket.getTotalAmount())
                .setTotalCount(redPacket.getTotalCount())
                .setRedPacketType(redPacket.getRedPacketType())
                .setRemainingAmount(redPacket.getRemainingAmount())
                .setRemainingCount(redPacket.getRemainingCount())
                .setStatus(redPacket.getStatus());
    }


    /**
     * 将领取记录转换为用户列表    查询的是领取记录表 ,该表的外键是红包id，记录了谁在什么时间领取了哪个红包多少金额
     * 通过该表可以查到领取用户的id，构造RedPacketUser
     * @param receives 红包领取记录
     * @return 用户列表
     */
    @Override
    public List<RedPacketUser> convertToUserList(List<RedPacketReceive> receives) {
        List<RedPacketUser> list = new ArrayList<>();
        for (RedPacketReceive redPacketReceive : receives) {
            Long userId = redPacketReceive.getReceiverId();
            User user = userMapper.selectById(userId);

            RedPacketUser redPacketUser = new RedPacketUser()
                    .setUserName(user.getUserName())
                    .setAvatar(user.getAvatar())
                    .setAmount(redPacketReceive.getAmount())
                    .setReceivedAt(String.valueOf(redPacketReceive.getReceivedAt()));
            list.add(redPacketUser);
        }
        return list;
    }
}
