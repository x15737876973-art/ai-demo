package com.xie.aidemo.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@RestController
public class AiTestController {

    // @Value 读的是【配置项名】，不是配置值
    @Value("${ai.api.key}")
    private String apiKey;

    @Value("${ai.api.url}")
    private String apiUrl;

    @Value("${ai.model}")
    private String model;

    @GetMapping("/test")
    public Object test() {
        RestTemplate rt = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);        // 用变量，不是常量

        Map<String, Object> body = Map.of(
                "model", model,                 // 用变量
                "messages", List.of(
                        Map.of("role", "user", "content", "用一句话介绍你自己")
                )
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        return rt.postForObject(apiUrl, request, Map.class);   // 用变量
    }
}