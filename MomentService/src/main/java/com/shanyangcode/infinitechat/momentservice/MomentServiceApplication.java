package com.shanyangcode.infinitechat.momentservice;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
@MapperScan("com.shanyangcode.infinitechat.momentservice.mapper")
public class MomentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MomentServiceApplication.class, args);
    }

}
