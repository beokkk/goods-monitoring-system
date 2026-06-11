package com.inventory.system;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling; // 1. 导入这个

@SpringBootApplication
@MapperScan("com.inventory.system.mapper")
@EnableScheduling // 2. 加上这个注解
public class InventorySystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(InventorySystemApplication.class, args);
    }
}