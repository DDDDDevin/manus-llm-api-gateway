package com.llm.gateway.service.provider;

import com.llm.gateway.config.ProviderProperties;
import com.llm.gateway.model.request.ChatRequest;
import com.llm.gateway.model.response.ChatResponse;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * LLM提供商接口
 */
public interface LlmProvider {
    
    /**
     * 初始化提供商
     * 
     * @param properties 提供商配置
     */
    void initialize(ProviderProperties properties);
    
    /**
     * 获取提供商名称
     * 
     * @return 提供商名称
     */
    String getName();
    
    /**
     * 获取提供商类型
     * 
     * @return 提供商类型
     */
    String getType();
    
    /**
     * 是否支持指定模型
     * 
     * @param model 模型名称
     * @return 是否支持
     */
    boolean supportsModel(String model);
    
    /**
     * 同步聊天请求
     * 
     * @param request 请求对象
     * @return 响应对象
     */
    ChatResponse chat(ChatRequest request);
    
    /**
     * 流式聊天请求
     * 
     * @param request 请求对象
     * @param emitter SSE发射器
     */
    void chatStream(ChatRequest request, SseEmitter emitter);
    
    /**
     * 获取优先级
     * 
     * @return 优先级
     */
    int getPriority();
    
    /**
     * 是否启用
     * 
     * @return 是否启用
     */
    boolean isEnabled();
}
