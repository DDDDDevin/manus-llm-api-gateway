package com.llm.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * LLM API Gateway 启动类
 * 
 * @author LLM Gateway Team
 * @version 1.0.0
 */
@SpringBootApplication
public class LlmGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(LlmGatewayApplication.class, args);
        System.out.println("===========================================");
        System.out.println("LLM API Gateway 启动成功!");
        System.out.println("API文档: http://localhost:8080/api/chat");
        System.out.println("===========================================");
    }
}
