package com.example.lt;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@MapperScan("com.example.lt.mapper")
@EnableAsync
public class LtApplication {

    public static void main(String[] args) {
        SpringApplication.run(LtApplication.class, args);
    }

}
