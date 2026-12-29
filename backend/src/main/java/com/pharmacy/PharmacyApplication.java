package com.pharmacy;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 连锁药店运营管理系统 启动类
 */
@SpringBootApplication
@MapperScan("com.pharmacy.mapper")
public class PharmacyApplication {

    public static void main(String[] args) {
        SpringApplication.run(PharmacyApplication.class, args);
        System.out.println("连锁药店运营管理系统后端启动成功: http://localhost:3000");
    }
}
