package com.echo.dotmart;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling // 允许 Spring 运行定时任务
public class DotMartApplication {

    public static void main(String[] args) {
        SpringApplication.run(DotMartApplication.class, args);
    }

}
