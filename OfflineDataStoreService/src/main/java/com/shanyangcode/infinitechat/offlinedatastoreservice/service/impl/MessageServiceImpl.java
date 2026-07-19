package com.shanyangcode.infinitechat.offlinedatastoreservice.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.shanyangcode.infinitechat.offlinedatastoreservice.common.TextMessage;
import com.shanyangcode.infinitechat.offlinedatastoreservice.common.TextMessageBody;
import com.shanyangcode.infinitechat.offlinedatastoreservice.constant.config.ConfigEnum;
import com.shanyangcode.infinitechat.offlinedatastoreservice.data.offlineMessage.*;
import com.shanyangcode.infinitechat.offlinedatastoreservice.data.offlineMessage.redPacket.RedPacketMessageBody;
import com.shanyangcode.infinitechat.offlinedatastoreservice.mapper.MessageMapper;
import com.shanyangcode.infinitechat.offlinedatastoreservice.model.Message;
import com.shanyangcode.infinitechat.offlinedatastoreservice.model.RedPacket;
import com.shanyangcode.infinitechat.offlinedatastoreservice.model.Session;
import com.shanyangcode.infinitechat.offlinedatastoreservice.model.User;
import com.shanyangcode.infinitechat.offlinedatastoreservice.service.MessageService;
import com.shanyangcode.infinitechat.offlinedatastoreservice.service.SessionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.validation.constraints.NotEmpty;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * @ClassName MessageServiceImpl
 * @Description
 * @Author XiaoLuo
 * @Date 2025/8/30 11:51
 */
@Service
@Slf4j
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {


    private final UserSessionServiceImpl userSessionService;
    private final MessageMapper messageMapper;
    private final SessionService sessionService;

    @Autowired
    public MessageServiceImpl(UserSessionServiceImpl userSessionService, MessageMapper messageMapper, SessionService sessionService) {
        this.userSessionService = userSessionService;
        this.messageMapper = messageMapper;
        this.sessionService = sessionService;
    }

    @Override
    public OfflineMessageResponse getOfflineMessage(OfflineMessageRequest request) {
        Set<Long> sessionIds = userSessionService.findSessionIdByUserId(request.getUserId());

        OfflineMessageResponse offlineMessageResponse = new OfflineMessageResponse();
        List<OfflineMessage> offlineMessageList = new ArrayList<>();

        //没有消息
        if (sessionIds == null || sessionIds.isEmpty()) {
            offlineMessageResponse.setOfflineMessages(offlineMessageList);
            return offlineMessageResponse;
        }

        //有消息的话去获取sessionList的中的消息
        //sessionIds中包含与该用户有关的所有id，根据这些sessionId去message表里查询特定时间后的消息
        HashMap<Long, List<OfflineMessageDetail>> offlineMsgDetails = this.findOfflineMsgBySessionId(sessionIds, request.getTime());
        List<Session> sessions = sessionService.listByIds(sessionIds);

        for (Session session : sessions) {
            OfflineMessage offlineMessage = new OfflineMessage();

            offlineMessage.setSessionId(session.getId().toString());
            offlineMessage.setSessionType(session.getType());

            //如果是群聊
            if (Objects.equals(session.getType(), Integer.valueOf(ConfigEnum.GROUP_TYPE.getValue()))) {
                offlineMessage.setSessionName(session.getName());
                offlineMessage.setSessionAvatar(ConfigEnum.GROUP_AVATAR.getText());
            }

            //从map中找到sessionId对应的List<offlineMessageDetails>
            List<OfflineMessageDetail> offlineMessageDetails =
                    offlineMsgDetails.getOrDefault(session.getId(), Collections.emptyList());
            offlineMessage.setOfflineMessageDetails(offlineMessageDetails);
            offlineMessage.setTotal((long) offlineMessageDetails.size());


            offlineMessageList.add(offlineMessage);

        }

        offlineMessageResponse.setOfflineMessages(offlineMessageList);

        return offlineMessageResponse;
    }

    //创建以会话为维度的消息体
    private HashMap<Long, List<OfflineMessageDetail>> findOfflineMsgBySessionId(Set<Long> sessionId, @NotEmpty(message = "时间不能为空") String time) {
        HashMap<Long, List<OfflineMessageDetail>> messageMap = new HashMap<>();

        LocalDateTime dateTime = LocalDateTime.parse(time, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        MPJLambdaWrapper<Message> wrapper = new MPJLambdaWrapper<Message>()
                .selectAll(Message.class)
                .selectAll(RedPacket.class)
                .selectAll(User.class)
                .selectAssociation(RedPacket.class, Message::getRedPacket)
                .selectAssociation(User.class, Message::getUser)
                .in("t.session_id", sessionId)
                //>=
                .ge("t.created_at", dateTime)
                .leftJoin(RedPacket.class, RedPacket::getRedPacketId, Message::getContent)
                .leftJoin(User.class, User::getUserId, Message::getSenderId);
        List<Message> messages = messageMapper.selectJoinList(Message.class, wrapper);
        log.info("message:{}", messages);

        //messages是一定时间内所有与该用户有关的消息，所以要把消息归类到具体的会话中
        for (Message message : messages) {
            OfflineMessageDetail offlineMessageDetail = new OfflineMessageDetail();
            OfflineMessageBody offlineMessageBody = new OfflineMessageBody();

            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            offlineMessageBody.setContent(message.getContent());
            offlineMessageBody.setCreatedAt(format.format(message.getUpdatedAt()));
            if (message.getReplyId() != null) {
                offlineMessageBody.setReplyId(message.getReplyId().toString());
            }

            offlineMessageDetail.setOfflineMessageBody(offlineMessageBody);

            //如果是红包消息则设置红包封面文案
            if (message.getType().equals(Integer.valueOf(ConfigEnum.MESSAGE_TYPE.getValue()))) {
                OfflineRedPacketMessageBody offlineRedPacketMessageBody = new OfflineRedPacketMessageBody(message.getRedPacket().getRedPacketWrapperText());
                BeanUtils.copyProperties(offlineMessageBody, offlineRedPacketMessageBody);

            }

            //设置发送人信息
            offlineMessageDetail.setSendUserId(String.valueOf(message.getUser().getUserId()));
            offlineMessageDetail.setUserName(message.getUser().getUserName());
            //设置消息详情
            offlineMessageDetail.setMessageId(String.valueOf(message.getMessageId()));
            offlineMessageDetail.setType(message.getType());
            offlineMessageDetail.setAvatar(message.getUser().getAvatar());

            messageMap
                    //如果没有这个key的话 新建一个list添加进去
                    .computeIfAbsent(message.getSessionId(), k -> new ArrayList<>())
                    .add(offlineMessageDetail);

        }
        return messageMap;
    }

    @Override
    public void saveOfflineMessage(String message) {
        KafkaMsgVO kafkaMsg = JSONUtil.toBean(message, KafkaMsgVO.class);

        Message msg = new Message();
        msg.setMessageId(kafkaMsg.getMessageId());
        msg.setSenderId(kafkaMsg.getSendUserId());
        msg.setSessionId(kafkaMsg.getSessionId());
        msg.setType(kafkaMsg.getType());
        msg.setSessionType(kafkaMsg.getSessionType());
        msg.setCreatedAt(kafkaMsg.getCreateAt());

        // 根据类型不同设置消息内容
        switch (kafkaMsg.getType()) {
            case 1: // 文本
                log.info(kafkaMsg.getBody().toString());
                TextMessageBody textMsgBody = JSONUtil.toBean(kafkaMsg.getBody().toString(), TextMessageBody.class);;
                msg.setContent(textMsgBody.getContent());
                msg.setReplyId(textMsgBody.getReplyId());
                break;
            case 5: // 红包
                RedPacketMessageBody redPacketMessageBody = JSONUtil.toBean(kafkaMsg.getBody().toString(), RedPacketMessageBody.class);
                msg.setContent(redPacketMessageBody.getContent());
                msg.setReplyId(null);
                break;
            default:
                msg.setContent(JSONUtil.toJsonStr(kafkaMsg.getBody()));
        }

        int insert = this.baseMapper.insert(msg);
        if (insert <= 0) {
            throw new RuntimeException("保存离线消息失败");
        }
    }

}
