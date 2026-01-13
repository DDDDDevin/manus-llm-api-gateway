package com.llm.gateway.service.provider;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.llm.gateway.config.ProviderProperties;
import okhttp3.OkHttpClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 抽象LLM提供商基类
 */
public abstract class AbstractLlmProvider implements LlmProvider {
    
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    protected final OkHttpClient httpClient;
    protected final ObjectMapper objectMapper;
    
    protected ProviderProperties properties;
    
    public AbstractLlmProvider(OkHttpClient httpClient, ObjectMapper objectMapper) {
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
    }
    
    @Override
    public void initialize(ProviderProperties properties) {
        this.properties = properties;
        logger.info("初始化提供商: {} (类型: {})", properties.getName(), properties.getType());
    }
    
    @Override
    public String getName() {
        return properties.getName();
    }
    
    @Override
    public String getType() {
        return properties.getType();
    }
    
    @Override
    public boolean supportsModel(String model) {
        if (properties.getModels() == null || properties.getModels().isEmpty()) {
            return true;
        }
        return properties.getModels().contains(model);
    }
    
    @Override
    public int getPriority() {
        return properties.getPriority();
    }
    
    @Override
    public boolean isEnabled() {
        return properties.getEnabled();
    }
    
    /**
     * 构建授权头
     * 
     * @return 授权头值
     */
    protected String buildAuthHeader() {
        return "Bearer " + properties.getApiKey();
    }
}
