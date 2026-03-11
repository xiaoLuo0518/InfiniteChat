package com.shanyangcode.infinitechat.messagingservice.exception;

import java.util.concurrent.CompletableFuture;

public class ServiceException extends RuntimeException {
    public ServiceException(String message) {
        super(message);
    }
    public ServiceException(String message,Exception e) {
        super(message,e);
    }

    public static void main(String[] args) {
        CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
            System.out.println("执行任务中...");
            return "任务完成";
        });

        // 注册一个回调
        future.thenAccept(value -> {
            System.out.println("回调触发：" + value);
        });
    }





}
