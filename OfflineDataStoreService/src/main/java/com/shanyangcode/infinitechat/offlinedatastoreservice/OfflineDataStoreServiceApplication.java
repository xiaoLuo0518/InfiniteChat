package com.shanyangcode.infinitechat.offlinedatastoreservice;

import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.shanyangcode.infinitechat.offlinedatastoreservice.mapper")
public class OfflineDataStoreServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OfflineDataStoreServiceApplication.class, args);
    }

}
