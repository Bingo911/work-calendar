package com.calendar.cn.app;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.calendar.cn")
@MapperScan("com.calendar.cn.infrastructure.mapper")
@EnableScheduling
@EnableDiscoveryClient
public class HolidayCnApplication {

    public static void main(String[] args) {
        SpringApplication.run(HolidayCnApplication.class, args);
    }
}
