package com.lsu.accounting;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 在线记账系统启动类
 */
@SpringBootApplication
@MapperScan("com.lsu.accounting.mapper")
public class OnlineAccountingApplication {

    public static void main(String[] args) {
        SpringApplication.run(OnlineAccountingApplication.class, args);
    }
}
