package com.llm.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * LLM提供商配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "llm")
public class LlmProviderConfig {
    
    /**
     * 提供商列表
     */
    private List<ProviderProperties> providers = new ArrayList<>();
    
    /**
     * 路由配置
     */
    private RoutingConfig routing = new RoutingConfig();
    
    @Data
    public static class RoutingConfig {
        /**
         * 路由策略: priority(优先级), round-robin(轮询), random(随机)
         */
        private String strategy = "priority";
        
        /**
         * 是否启用重试
         */
        private Boolean retryEnabled = true;
        
        /**
         * 重试次数
         */
        private Integer retryTimes = 2;
    }
}
