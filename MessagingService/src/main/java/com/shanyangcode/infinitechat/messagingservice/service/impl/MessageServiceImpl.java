package com.shanyangcode.infinitechat.messagingservice.service.impl;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shanyangcode.infinitechat.messagingservice.constants.ConfigEnum;
import com.shanyangcode.infinitechat.messagingservice.constants.SessionType;
import com.shanyangcode.infinitechat.messagingservice.constants.UserConstants;
import com.shanyangcode.infinitechat.messagingservice.data.sendMsg.AppMessage;
import com.shanyangcode.infinitechat.messagingservice.data.sendMsg.KafkaMsgVO;
import com.shanyangcode.infinitechat.messagingservice.data.sendMsg.SendMsgRequest;
import com.shanyangcode.infinitechat.messagingservice.data.sendMsg.SendMsgResponse;
import com.shanyangcode.infinitechat.messagingservice.exception.ServiceException;
import com.shanyangcode.infinitechat.messagingservice.feign.RealtimeCommunicationFeignClient;
import com.shanyangcode.infinitechat.messagingservice.mapper.FriendMapper;
import com.shanyangcode.infinitechat.messagingservice.mapper.MessageMapper;
import com.shanyangcode.infinitechat.messagingservice.mapper.UserMapper;
import com.shanyangcode.infinitechat.messagingservice.model.Friend;
import com.shanyangcode.infinitechat.messagingservice.model.Message;
import com.shanyangcode.infinitechat.messagingservice.model.Session;
import com.shanyangcode.infinitechat.messagingservice.model.User;
import com.shanyangcode.infinitechat.messagingservice.service.MessageService;
import com.shanyangcode.infinitechat.messagingservice.service.UserSessionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;


/**
 * @ClassName MessageServiceImpl
 * @Description
 * @Author XiaoLuo
 * @Date 2025/8/15 17:48
 */
@Service
@Slf4j
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    private static final int CORE_POOL_SIZE = 5;
    private static final int MAX_POOL_SIZE = 10;
    private static final long KEEP_ALIVE_TIME = 60L; // 60秒
    private static final int QUEUE_CAPACITY = 100;
    private static final int STATUS_ACTIVE = 1;
    private static final String DEFAULT_SESSION_AVATAR = "";
    private static final String TIME_ZONE_SHANGHAI = "Asia/Shanghai";

    private final UserServiceImpl userService;
    private final FriendMapper friendMapper;
    private final UserSessionService userSessionService;
    private final DiscoveryClient discoveryClient;
    private final UserMapper userMapper;
    private final SessionServiceimpl sessionService;
    private final StringRedisTemplate redisTemplate;
    private final RealtimeCommunicationFeignClient realtimeCommunicationFeignClient;

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ThreadPoolExecutor groupMessageExecutor;

    @Autowired
    public MessageServiceImpl(UserServiceImpl userService, FriendMapper friendMapper,
                              UserSessionService userSessionService, DiscoveryClient discoveryClient,
                              UserMapper userMapper, SessionServiceimpl sessionService,
                              StringRedisTemplate redisTemplate, KafkaTemplate<String, String> kafkaTemplate,
                              RealtimeCommunicationFeignClient realtimeCommunicationFeignClient) {
        this.userService = userService;
        this.friendMapper = friendMapper;
        this.userSessionService = userSessionService;
        this.discoveryClient = discoveryClient;
        this.userMapper = userMapper;
        this.sessionService = sessionService;
        this.redisTemplate = redisTemplate;
        this.kafkaTemplate = kafkaTemplate;
        this.realtimeCommunicationFeignClient = realtimeCommunicationFeignClient;
        this.groupMessageExecutor = new ThreadPoolExecutor(
                CORE_POOL_SIZE,
                MAX_POOL_SIZE,
                KEEP_ALIVE_TIME,
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(QUEUE_CAPACITY),
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
        ;
    }

    @Override
    public SendMsgResponse sendMessage(SendMsgRequest sendMsgRequest) {
        validateRequest(sendMsgRequest);
        //1.校验发送者
        validateSender(sendMsgRequest);
        //2.判断是群聊还是单聊，群聊的话获取用户名单
        List<Long> receiverIds = this.getReceiverUserIds(sendMsgRequest);

        //3.构建消息
        validateReceiver(receiverIds);
        AppMessage appMessage = this.buildMessage(sendMsgRequest, receiverIds);
        Long messageId = this.generateMessageId();
        Date created = new Date();

        appMessage.setMessageId(messageId);
        appMessage.setCreatedAt(formatDate(created));

        //4.通过redis查询接收者对应的websocket服务地址并转发
        sendKafkaMessage(sendMsgRequest,messageId, created);
        //TODO:转发给RealTimeCommunicationService
        sendRealTimeMessage(sendMsgRequest, appMessage, created);
        return buildResponseMsgVo(appMessage);

    }

    private void sendKafkaMessage(SendMsgRequest sendMsgRequest, Long messageId, Date created) {
        KafkaMsgVO kafkaMsgVO = new KafkaMsgVO();

        BeanUtils.copyProperties(sendMsgRequest, kafkaMsgVO);
        kafkaMsgVO.setMessageId(messageId);
        kafkaMsgVO.setCreateAt(created);
        kafkaMsgVO.setBody(sendMsgRequest.getData());

        String kafkaJson = JSON.toJSONString(kafkaMsgVO);
        log.info("发送kafka消息：{}", kafkaJson);

        kafkaTemplate.send(ConfigEnum.KAFKA_TOPICS.getValue(), sendMsgRequest.getSessionId().toString(), kafkaJson)
                .addCallback(result -> {
                            if (result != null) {
                                log.info("kafka消息发送成功:{}", result.getRecordMetadata());
                            }
                        }
                        , ex -> log.error("kafka消息发送成功:{}", ex.getMessage()));
    }

    private SendMsgResponse buildResponseMsgVo(AppMessage appMessage) {
        SendMsgResponse responseMsgVo = new SendMsgResponse();
        BeanUtils.copyProperties(appMessage, responseMsgVo);
        responseMsgVo.setSessionId(String.valueOf(appMessage.getSessionId()));
        responseMsgVo.setCreatedAt(appMessage.getCreatedAt());
        return responseMsgVo;
    }

    private void sendRealTimeMessage(SendMsgRequest sendMsgRequest, AppMessage appMessage, Date created) {
        //通过discoveryClient查找RealTimeCommunicationService实例
        List<ServiceInstance> serviceInstances = discoveryClient.getInstances("RealTimeCommunicationService");
        if (serviceInstances.isEmpty()) {
            {
                throw new ServiceException("没有可用的RealTimeCommunicationService实例");
            }
        }

        //根据会话类型转发消息
        if (Objects.equals(sendMsgRequest.getSessionType(), SessionType.SINGLE.getValue())) {
            String nettyServerIP = redisTemplate.opsForValue().get(UserConstants.USER_SESSION + sendMsgRequest.getReceiverUserId());
            sendSingleMessage(sendMsgRequest, appMessage, nettyServerIP);
        } else {
            sendGroupMessage(serviceInstances, appMessage);
        }


    }

    private void sendSingleMessage(SendMsgRequest sendMsgRequest, AppMessage appMessage, String nettyServerIP) {
        String receiveUserId = String.valueOf(sendMsgRequest.getReceiverUserId());
        try {
            if (nettyServerIP != null) {
                realtimeCommunicationFeignClient.sendMessage(
                        URI.create("http://" + nettyServerIP + ":8083"), appMessage);
            } else {
                log.info("接收者已下线: {}", receiveUserId);
            }
        } catch (Exception e) {
            log.error("发送单聊消息失败: {}", e.getMessage());
            throw new ServiceException("发送单聊消息失败");
        }
    }

    private void sendGroupMessage(List<ServiceInstance> serviceInstances, AppMessage appMessage) {
        for (ServiceInstance instance : serviceInstances) {
            groupMessageExecutor.submit(() -> {
                try {
                    realtimeCommunicationFeignClient.sendMessage(instance.getUri(), appMessage);
                    log.info("成功发送群聊消息到 {}", instance.getUri());
                } catch (Exception e) {
                    log.error("发送群聊消息到 {} 失败: {}", instance.getUri(), e.getMessage());
                    // 根据需求，可以在此处添加重试机制或其他错误处理逻辑
                }
            });
        }
    }


    //对日期进行格式调整
    private String formatDate(Date date) {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        formatter.setTimeZone(TimeZone.getTimeZone(TIME_ZONE_SHANGHAI));
        return formatter.format(date);
    }

    //构建发给netty的消息
    private AppMessage buildMessage(SendMsgRequest sendMsgRequest, List<Long> receiverIds) {
        AppMessage appMessage = new AppMessage();
        BeanUtils.copyProperties(sendMsgRequest, appMessage);
        appMessage.setBody(sendMsgRequest.getData());
        appMessage.setReceiveUserIds(receiverIds);

        User sendUser = userMapper.selectById(sendMsgRequest.getSendUserId());
        appMessage.setAvatar(sendUser.getAvatar());
        appMessage.setUserName(sendUser.getUserName());

        Session session = sessionService.getById(sendMsgRequest.getSessionId());
        if (session == null || session.getStatus() != STATUS_ACTIVE) {
            throw new ServiceException("会话不存在或已失效");
        }
        if (!Objects.equals(session.getType(), sendMsgRequest.getSessionType())) {
            throw new ServiceException("会话类型不匹配");
        }
        log.info("会话id:{}", session.getId());
        log.info("会话信息:{}", session);
        //单聊逻辑
        if (appMessage.getSessionType().equals(SessionType.SINGLE.getValue())) {
            //单聊的话不用设置（群聊）头像和名称
            appMessage.setSessionAvatar(null);
            appMessage.setSessionName(null);

        } else {
            appMessage.setSessionName(DEFAULT_SESSION_AVATAR);
            appMessage.setSessionName(session.getName());
        }

        return appMessage;

    }

    //校验接收者的合法性
    private void validateReceiver(List<Long> receiverIds) {
        if (receiverIds == null || receiverIds.isEmpty()) {
            throw new ServiceException("接受者列表为空!");
        }
    }

    //校验发送者的合法性
    private void validateSender(SendMsgRequest sendMsgRequest) {
        User sendUser = userService.getById(sendMsgRequest.getSendUserId());
        log.info("发送者状态：{}", sendUser);
        if (sendUser == null || sendUser.getStatus() != STATUS_ACTIVE) {
            throw new ServiceException("发送者状态异常");
        }

    }

    private void validateRequest(SendMsgRequest sendMsgRequest) {
        if (sendMsgRequest == null) {
            throw new ServiceException("请求体不能为空");
        }
        if (sendMsgRequest.getSendUserId() == null) {
            throw new ServiceException("发送者不能为空");
        }
        if (sendMsgRequest.getSessionId() == null) {
            throw new ServiceException("会话ID不能为空");
        }
        if (!Objects.equals(sendMsgRequest.getSessionType(), SessionType.SINGLE.getValue())
                && !Objects.equals(sendMsgRequest.getSessionType(), SessionType.GROUP.getValue())) {
            throw new ServiceException("无效的会话类型");
        }
        if (sendMsgRequest.getType() == null || sendMsgRequest.getData() == null) {
            throw new ServiceException("消息类型和内容不能为空");
        }
    }


    private List<Long> getReceiverUserIds(SendMsgRequest sendMsgRequest) {
        List<Long> sessionUserIds = userSessionService.getUserIdsBySessionId(sendMsgRequest.getSessionId());
        if (!sessionUserIds.contains(sendMsgRequest.getSendUserId())) {
            throw new ServiceException("发送者不在该会话内");
        }

        List<Long> receiverIds = new ArrayList<>(sessionUserIds);
        receiverIds.remove(sendMsgRequest.getSendUserId());
        int sessionType = sendMsgRequest.getSessionType();
        //单聊逻辑
        if (sessionType == SessionType.SINGLE.getValue()) {
            if (receiverIds.size() != 1) {
                throw new ServiceException("单聊会话成员数据异常");
            }
            Long receiverId = receiverIds.get(0);
            if (sendMsgRequest.getReceiverUserId() != null
                    && !Objects.equals(sendMsgRequest.getReceiverUserId(), receiverId)) {
                throw new ServiceException("接收者不属于该会话");
            }
            // 客户端可以省略 receiverUserId，以服务端会话成员关系为准。
            sendMsgRequest.setReceiverUserId(receiverId);
            //校验好友关系
            validateSingleSession(sendMsgRequest.getSendUserId(), receiverId);
        }
        //群聊逻辑
        else {
            log.info("群聊接受者列表:{}", receiverIds);
        }

        return receiverIds;
    }

    //验证好友关系
    private void validateSingleSession(Long sendUserId, Long receiverId) {
        User receiverUser = userService.getById(receiverId);
        if (receiverUser == null || receiverUser.getStatus() != STATUS_ACTIVE) {
            throw new ServiceException("接收者" + receiverId + "状态异常");
        }

        Friend friend = friendMapper.selectFriendship(sendUserId, receiverId);

        log.info("发送者id:{},接收者id:{}", sendUserId, receiverId);

        if (friend == null || friend.getStatus() != STATUS_ACTIVE) {
            throw new ServiceException("发送者" + sendUserId + "接收者" + receiverId + "不是好友关系");
        }
    }


    //雪花算法生成消息唯一id
    private Long generateMessageId() {
        Snowflake snowflake = IdUtil.getSnowflake(
                Integer.parseInt(ConfigEnum.WORKED_ID.getValue()),
                Integer.parseInt(ConfigEnum.DATACENTER_ID.getValue())
        );
        return snowflake.nextId();
    }
}
