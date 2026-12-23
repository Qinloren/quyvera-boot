package com.zeeyeh.quyvera;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 启动器
 * @author Qinloren
 */
@EnableScheduling
@SpringBootApplication
@MapperScan(basePackages = "com.zeeyeh.quyvera.mapper")
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
