package com.llm.gateway.config;

import lombok.Data;

import java.util.List;

/**
 * 单个提供商配置
 */
@Data
public class ProviderProperties {
    
    /**
     * 提供商名称
     */
    private String name;
    
    /**
     * 提供商类型: openai, claude, gemini, custom
     */
    private String type;
    
    /**
     * API密钥
     */
    private String apiKey;
    
    /**
     * API基础URL
     */
    private String baseUrl;
    
    /**
     * 是否启用
     */
    private Boolean enabled = true;
    
    /**
     * 优先级(数字越小优先级越高)
     */
    private Integer priority = 999;
    
    /**
     * 支持的模型列表
     */
    private List<String> models;
    
    /**
     * 超时时间(秒)
     */
    private Integer timeout = 60;
    
    /**
     * 重试次数
     */
    private Integer retryTimes = 0;
}
