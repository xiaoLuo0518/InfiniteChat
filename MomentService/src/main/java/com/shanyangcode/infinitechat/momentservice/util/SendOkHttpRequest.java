package com.shanyangcode.infinitechat.momentservice.util;

/*
  @ClassName SendOkHttpRequest
 * @Description
 * @Author XiaoLuo
 * @Date 2025/9/2 10:46
 */

import com.alibaba.fastjson.JSON;
import com.shanyangcode.infinitechat.momentservice.cosntant.ConfigEnum;
import com.shanyangcode.infinitechat.momentservice.cosntant.ErrorEnum;
import com.shanyangcode.infinitechat.momentservice.exception.MessageSendFailureException;
import com.shanyangcode.infinitechat.momentservice.exception.ServiceUnavailableException;
import com.shanyangcode.infinitechat.momentservice.model.vo.MomentRTCVO;
import jdk.nashorn.internal.runtime.regexp.joni.Config;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * HTTP请求发送组件
 * 负责向实时通信服务发送通知
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class SendOkHttpRequest {
    /**
     * 用于线程池的默认线程数
     */
    private static final int DEFAULT_THREAD_POOL_SIZE = 5;

    /**
     * Redis模板
     */
    private final RedisTemplate<String, String> stringRedisTemplate;

    /**
     * 服务发现客户端
     */
    private final DiscoveryClient discoveryClient;


    /**
     * 发送通知
     * @param notificationData 通知数据
     * @param senderUserId 发送者用户ID
     * @param notificationType 通知类型
     * @param momentId 朋友圈ID
     * @throws Exception 发送过程中可能发生的异常
     */
    public void sendNotification(MomentRTCVO notificationData, Long senderUserId, Integer notificationType, Long momentId) {
        //获取可用的实时通信服务实例
        List<ServiceInstance> instances = getServiceInstances();
        String requestBody = JSON.toJSONString(notificationData);

        //发送请求
        sendRequestToService(instances,requestBody);
    }
    /**
     * 向服务实例发送请求
     *
     * @param instances 服务实例列表
     * @param requestBodyJson JSON格式的请求体
     */
    private void sendRequestToService(List<ServiceInstance> instances, String requestBodyJson) {
        //创建线程池
        ExecutorService executorService = Executors.newFixedThreadPool(DEFAULT_THREAD_POOL_SIZE);
        //创建http客户端
        OkHttpClient client = new OkHttpClient();
        MediaType mediaType = MediaType.get(ConfigEnum.MEDIA_TYPE.getValue());

        //创建请求体
        RequestBody requestBody = RequestBody.create(mediaType,requestBodyJson);

        //向每个实例发送请求
        for (ServiceInstance serviceInstance:instances){
            executorService.submit(()-> {
                sendRequestToInstance(serviceInstance, client, requestBody, requestBodyJson);
            });
        }

        //关闭线程池
        executorService.shutdown();
    }

    //向单个服务实例发送请求
    private void sendRequestToInstance(ServiceInstance instance, OkHttpClient client, RequestBody requestBody, String originalJson) {
        try{
            //构建请求
            String url = String.valueOf(instance.getUri()) + ConfigEnum.NOTICE_URL.getValue();
            Request request = new Request.Builder()
                    .url(url)
                    .post(requestBody)
                    .build();

            //执行请求
            client.newCall(request).execute();
            log.debug("成功向{}发送通知",instance.getUri());
        } catch (IOException e) {
            log.debug("向{}发送通知失败{}",instance.getUri(),e.getMessage());
            throw new MessageSendFailureException(
                    ErrorEnum.MESSAGE_SEND_FAILURE,
                    originalJson,
                    e
            );
        }
    }

    /**
     * 获取实时通信服务实例
     *
     * @return 服务实例列表
     * @throws ServiceUnavailableException 服务不可用时抛出异常
     */
    private List<ServiceInstance> getServiceInstances() {
        List<ServiceInstance> instances = discoveryClient.getInstances("RealTimeCommunicationService");
        if (instances.isEmpty()){
            log.error("没有可用的实时通信服务");
            throw new ServiceUnavailableException();
        }
        return instances;
    }


}
