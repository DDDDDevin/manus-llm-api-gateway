package com.llm.gateway.controller;

import com.llm.gateway.model.request.ChatRequest;
import com.llm.gateway.model.response.ChatResponse;
import com.llm.gateway.service.LlmService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * LLM API控制器
 */
@RestController
@RequestMapping("/api")
public class LlmApiController {
    
    private static final Logger logger = LoggerFactory.getLogger(LlmApiController.class);
    
    private final LlmService llmService;
    
    public LlmApiController(LlmService llmService) {
        this.llmService = llmService;
    }
    
    /**
     * 健康检查
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }
    
    /**
     * 同步聊天接口
     */
    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        logger.info("收到聊天请求,模型: {}, 提供商: {}", request.getModel(), request.getProvider());
        
        // 如果请求中指定了stream=true,返回错误提示
        if (Boolean.TRUE.equals(request.getStream())) {
            return ResponseEntity.badRequest().body(
                ChatResponse.builder()
                    .error(ChatResponse.ErrorInfo.builder()
                        .message("流式请求请使用 /api/chat/stream 接口")
                        .code("invalid_request")
                        .type("validation_error")
                        .build())
                    .build()
            );
        }
        
        ChatResponse response = llmService.chat(request);
        return ResponseEntity.ok(response);
    }
    
    /**
     * 流式聊天接口
     */
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chatStream(@Valid @RequestBody ChatRequest request) {
        logger.info("收到流式聊天请求,模型: {}, 提供商: {}", request.getModel(), request.getProvider());
        return llmService.chatStream(request);
    }
}
