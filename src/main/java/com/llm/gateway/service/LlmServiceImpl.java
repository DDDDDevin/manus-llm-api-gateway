package com.llm.gateway.service;

import com.llm.gateway.config.LlmProviderConfig;
import com.llm.gateway.exception.LlmException;
import com.llm.gateway.model.request.ChatRequest;
import com.llm.gateway.model.response.ChatResponse;
import com.llm.gateway.service.provider.LlmProvider;
import com.llm.gateway.service.provider.ProviderFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

/**
 * LLM服务实现
 */
@Service
public class LlmServiceImpl implements LlmService {
    
    private static final Logger logger = LoggerFactory.getLogger(LlmServiceImpl.class);
    
    private final ProviderFactory providerFactory;
    private final LlmProviderConfig config;
    
    public LlmServiceImpl(ProviderFactory providerFactory, LlmProviderConfig config) {
        this.providerFactory = providerFactory;
        this.config = config;
    }
    
    @Override
    public ChatResponse chat(ChatRequest request) {
        LlmProvider provider = selectProvider(request);
        
        logger.info("使用提供商 {} 处理请求,模型: {}", provider.getName(), request.getModel());
        
        // 执行请求,支持重试
        int retryTimes = config.getRouting().getRetryEnabled() ? 
                config.getRouting().getRetryTimes() : 0;
        
        Exception lastException = null;
        
        for (int i = 0; i <= retryTimes; i++) {
            try {
                if (i > 0) {
                    logger.info("第{}次重试...", i);
                }
                return provider.chat(request);
            } catch (Exception e) {
                lastException = e;
                logger.error("请求失败: {}", e.getMessage());
                
                if (i < retryTimes) {
                    try {
                        Thread.sleep(1000L * (i + 1)); // 递增延迟
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }
        
        throw new LlmException("请求失败,已重试" + retryTimes + "次: " + 
                (lastException != null ? lastException.getMessage() : "未知错误"), lastException);
    }
    
    @Override
    public SseEmitter chatStream(ChatRequest request) {
        LlmProvider provider = selectProvider(request);
        
        logger.info("使用提供商 {} 处理流式请求,模型: {}", provider.getName(), request.getModel());
        
        SseEmitter emitter = new SseEmitter(300000L); // 5分钟超时
        
        // 异步处理流式响应
        new Thread(() -> {
            try {
                provider.chatStream(request, emitter);
            } catch (Exception e) {
                logger.error("流式请求处理异常", e);
                emitter.completeWithError(e);
            }
        }).start();
        
        return emitter;
    }
    
    /**
     * 选择提供商
     */
    private LlmProvider selectProvider(ChatRequest request) {
        // 如果指定了提供商,直接使用
        if (StringUtils.hasText(request.getProvider())) {
            return providerFactory.getProvider(request.getProvider());
        }
        
        // 根据模型选择提供商
        List<LlmProvider> providers = providerFactory.getProvidersByModel(request.getModel());
        
        if (providers.isEmpty()) {
            throw new LlmException("没有可用的提供商支持模型: " + request.getModel());
        }
        
        // 根据路由策略选择
        String strategy = config.getRouting().getStrategy();
        
        return switch (strategy.toLowerCase()) {
            case "priority" -> providers.get(0); // 优先级最高的
            case "round-robin" -> selectRoundRobin(providers);
            case "random" -> providers.get((int) (Math.random() * providers.size()));
            default -> providers.get(0);
        };
    }
    
    /**
     * 轮询选择(简化实现)
     */
    private int roundRobinIndex = 0;
    
    private LlmProvider selectRoundRobin(List<LlmProvider> providers) {
        if (providers.isEmpty()) {
            throw new LlmException("没有可用的提供商");
        }
        int index = roundRobinIndex % providers.size();
        roundRobinIndex++;
        return providers.get(index);
    }
}
