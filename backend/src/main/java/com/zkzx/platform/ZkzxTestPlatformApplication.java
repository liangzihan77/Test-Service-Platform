package com.zkzx.platform;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.zkzx.platform.mapper")
public class ZkzxTestPlatformApplication {
    public static void main(String[] args) {
        SpringApplication.run(ZkzxTestPlatformApplication.class, args);
    }
}
