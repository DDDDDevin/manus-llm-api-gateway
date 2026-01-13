package com.llm.gateway.service;

import com.llm.gateway.model.request.ChatRequest;
import com.llm.gateway.model.response.ChatResponse;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * LLM服务接口
 */
public interface LlmService {
    
    /**
     * 同步聊天
     * 
     * @param request 请求对象
     * @return 响应对象
     */
    ChatResponse chat(ChatRequest request);
    
    /**
     * 流式聊天
     * 
     * @param request 请求对象
     * @return SSE发射器
     */
    SseEmitter chatStream(ChatRequest request);
}
