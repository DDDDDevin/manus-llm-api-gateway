package com.llm.gateway.service.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.llm.gateway.exception.LlmException;
import com.llm.gateway.model.dto.Choice;
import com.llm.gateway.model.dto.Message;
import com.llm.gateway.model.dto.Usage;
import com.llm.gateway.model.request.ChatRequest;
import com.llm.gateway.model.response.ChatResponse;
import okhttp3.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Collections;
import java.util.UUID;

/**
 * Claude提供商实现
 * 
 * 注意: Claude API格式与OpenAI不同,需要进行格式转换
 */
@Component
public class ClaudeProvider extends AbstractLlmProvider {
    
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    
    public ClaudeProvider(OkHttpClient httpClient, ObjectMapper objectMapper) {
        super(httpClient, objectMapper);
    }
    
    @Override
    public ChatResponse chat(ChatRequest request) {
        try {
            String url = properties.getBaseUrl() + "/v1/messages";
            
            // 转换为Claude格式
            ObjectNode claudeRequest = convertToClaude(request);
            String requestBody = objectMapper.writeValueAsString(claudeRequest);
            
            Request httpRequest = new Request.Builder()
                    .url(url)
                    .header("x-api-key", properties.getApiKey())
                    .header("anthropic-version", "2023-06-01")
                    .header("Content-Type", "application/json")
                    .post(RequestBody.create(requestBody, JSON))
                    .build();
            
            logger.info("发送请求到Claude: {}", url);
            
            try (Response response = httpClient.newCall(httpRequest).execute()) {
                String responseBody = response.body() != null ? response.body().string() : "";
                
                if (!response.isSuccessful()) {
                    logger.error("Claude请求失败: {} - {}", response.code(), responseBody);
                    throw new LlmException("Claude请求失败: " + responseBody, "api_error");
                }
                
                // 转换为统一格式
                return convertFromClaude(responseBody, request.getModel());
            }
            
        } catch (IOException e) {
            logger.error("Claude请求异常", e);
            throw new LlmException("Claude请求异常: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void chatStream(ChatRequest request, SseEmitter emitter) {
        // Claude流式实现与OpenAI类似,这里简化处理
        emitter.completeWithError(new LlmException("Claude流式响应暂未实现"));
    }
    
    /**
     * 转换为Claude API格式
     */
    private ObjectNode convertToClaude(ChatRequest request) {
        ObjectNode claudeRequest = objectMapper.createObjectNode();
        
        claudeRequest.put("model", request.getModel());
        claudeRequest.put("max_tokens", request.getMaxTokens() != null ? request.getMaxTokens() : 4096);
        
        if (request.getTemperature() != null) {
            claudeRequest.put("temperature", request.getTemperature());
        }
        
        // 提取system消息和user/assistant消息
        String systemMessage = null;
        ArrayNode messages = objectMapper.createArrayNode();
        
        for (Message msg : request.getMessages()) {
            if ("system".equals(msg.getRole())) {
                systemMessage = msg.getContent();
            } else {
                ObjectNode msgNode = objectMapper.createObjectNode();
                msgNode.put("role", msg.getRole());
                msgNode.put("content", msg.getContent());
                messages.add(msgNode);
            }
        }
        
        if (systemMessage != null) {
            claudeRequest.put("system", systemMessage);
        }
        claudeRequest.set("messages", messages);
        
        return claudeRequest;
    }
    
    /**
     * 从Claude格式转换为统一格式
     */
    private ChatResponse convertFromClaude(String responseBody, String model) throws IOException {
        JsonNode claudeResponse = objectMapper.readTree(responseBody);
        
        String content = "";
        if (claudeResponse.has("content") && claudeResponse.get("content").isArray()) {
            JsonNode contentArray = claudeResponse.get("content");
            if (contentArray.size() > 0) {
                content = contentArray.get(0).get("text").asText();
            }
        }
        
        Message message = Message.builder()
                .role("assistant")
                .content(content)
                .build();
        
        Choice choice = Choice.builder()
                .index(0)
                .message(message)
                .finishReason(claudeResponse.has("stop_reason") ? claudeResponse.get("stop_reason").asText() : "stop")
                .build();
        
        Usage usage = null;
        if (claudeResponse.has("usage")) {
            JsonNode usageNode = claudeResponse.get("usage");
            usage = Usage.builder()
                    .promptTokens(usageNode.get("input_tokens").asInt())
                    .completionTokens(usageNode.get("output_tokens").asInt())
                    .totalTokens(usageNode.get("input_tokens").asInt() + usageNode.get("output_tokens").asInt())
                    .build();
        }
        
        return ChatResponse.builder()
                .id(claudeResponse.has("id") ? claudeResponse.get("id").asText() : UUID.randomUUID().toString())
                .object("chat.completion")
                .created(System.currentTimeMillis() / 1000)
                .model(model)
                .provider(getName())
                .choices(Collections.singletonList(choice))
                .usage(usage)
                .build();
    }
}
