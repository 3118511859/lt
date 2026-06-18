package com.example.lt.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
@Service
public class AiRemoteService {
    // 从yml读取AI服务地址
    @Value("${ai.service.url}")
    private String aiServiceUrl;

    @Resource
    private RestTemplate restTemplate;

    // 调用Spring AI 3.x项目
    public String chat(String message) {
        String url = aiServiceUrl + "/ai/chat?message=" + message;
        return restTemplate.getForObject(url, String.class);
    }
}
