package com.example.groupbuy;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.example.groupbuy.mapper")
@SpringBootApplication
public class CommunityGroupBuyApplication {

    public static void main(String[] args) {
        SpringApplication.run(CommunityGroupBuyApplication.class, args);
    }
}
