package com.example.lt.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("LT 聊天系统接口文档")
                        .description("前后端分离聊天项目 API 接口说明")
                        .version("1.0.0")
                        .contact(new Contact().name("开发"))
                );
    }
}