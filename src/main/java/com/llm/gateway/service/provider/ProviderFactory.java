package com.llm.gateway.service.provider;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.llm.gateway.config.LlmProviderConfig;
import com.llm.gateway.config.ProviderProperties;
import com.llm.gateway.exception.LlmException;
import okhttp3.OkHttpClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 提供商工厂
 */
@Component
public class ProviderFactory {
    
    private static final Logger logger = LoggerFactory.getLogger(ProviderFactory.class);
    
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final Map<String, LlmProvider> providerCache = new ConcurrentHashMap<>();
    
    public ProviderFactory(OkHttpClient httpClient, 
                          ObjectMapper objectMapper,
                          LlmProviderConfig config) {
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
        
        // 初始化所有提供商
        initializeProviders(config);
    }
    
    /**
     * 初始化所有提供商
     */
    private void initializeProviders(LlmProviderConfig config) {
        logger.info("开始初始化LLM提供商...");
        
        for (ProviderProperties props : config.getProviders()) {
            if (!props.getEnabled()) {
                logger.info("跳过未启用的提供商: {}", props.getName());
                continue;
            }
            
            try {
                LlmProvider provider = createProvider(props);
                provider.initialize(props);
                providerCache.put(props.getName(), provider);
                logger.info("成功初始化提供商: {} (类型: {})", props.getName(), props.getType());
            } catch (Exception e) {
                logger.error("初始化提供商失败: {}", props.getName(), e);
            }
        }
        
        logger.info("提供商初始化完成,共{}个可用提供商", providerCache.size());
    }
    
    /**
     * 创建提供商实例
     */
    private LlmProvider createProvider(ProviderProperties props) {
        String type = props.getType().toLowerCase();
        
        return switch (type) {
            case "openai" -> new OpenAIProvider(httpClient, objectMapper);
            case "claude" -> new ClaudeProvider(httpClient, objectMapper);
            // 可以继续添加其他提供商
            default -> throw new LlmException("不支持的提供商类型: " + type);
        };
    }
    
    /**
     * 获取指定名称的提供商
     */
    public LlmProvider getProvider(String name) {
        LlmProvider provider = providerCache.get(name);
        if (provider == null) {
            throw new LlmException("未找到提供商: " + name);
        }
        return provider;
    }
    
    /**
     * 获取所有启用的提供商
     */
    public List<LlmProvider> getAllProviders() {
        return new ArrayList<>(providerCache.values());
    }
    
    /**
     * 获取支持指定模型的提供商列表
     */
    public List<LlmProvider> getProvidersByModel(String model) {
        return providerCache.values().stream()
                .filter(p -> p.isEnabled() && p.supportsModel(model))
                .sorted((p1, p2) -> Integer.compare(p1.getPriority(), p2.getPriority()))
                .toList();
    }
}
