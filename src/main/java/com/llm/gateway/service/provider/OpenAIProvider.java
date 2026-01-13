package com.llm.gateway.service.provider;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.llm.gateway.exception.LlmException;
import com.llm.gateway.model.request.ChatRequest;
import com.llm.gateway.model.response.ChatResponse;
import okhttp3.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.concurrent.TimeUnit;

/**
 * OpenAI提供商实现
 */
@Component
public class OpenAIProvider extends AbstractLlmProvider {
    
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    
    public OpenAIProvider(OkHttpClient httpClient, ObjectMapper objectMapper) {
        super(httpClient, objectMapper);
    }
    
    @Override
    public ChatResponse chat(ChatRequest request) {
        try {
            String url = properties.getBaseUrl() + "/chat/completions";
            
            // 构建请求体
            String requestBody = objectMapper.writeValueAsString(request);
            
            Request httpRequest = new Request.Builder()
                    .url(url)
                    .header("Authorization", buildAuthHeader())
                    .header("Content-Type", "application/json")
                    .post(RequestBody.create(requestBody, JSON))
                    .build();
            
            logger.info("发送请求到OpenAI: {}", url);
            
            try (Response response = httpClient.newCall(httpRequest).execute()) {
                String responseBody = response.body() != null ? response.body().string() : "";
                
                if (!response.isSuccessful()) {
                    logger.error("OpenAI请求失败: {} - {}", response.code(), responseBody);
                    throw new LlmException("OpenAI请求失败: " + responseBody, "api_error");
                }
                
                ChatResponse chatResponse = objectMapper.readValue(responseBody, ChatResponse.class);
                chatResponse.setProvider(getName());
                
                return chatResponse;
            }
            
        } catch (IOException e) {
            logger.error("OpenAI请求异常", e);
            throw new LlmException("OpenAI请求异常: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void chatStream(ChatRequest request, SseEmitter emitter) {
        try {
            String url = properties.getBaseUrl() + "/chat/completions";
            
            // 设置流式请求
            request.setStream(true);
            String requestBody = objectMapper.writeValueAsString(request);
            
            Request httpRequest = new Request.Builder()
                    .url(url)
                    .header("Authorization", buildAuthHeader())
                    .header("Content-Type", "application/json")
                    .post(RequestBody.create(requestBody, JSON))
                    .build();
            
            logger.info("发送流式请求到OpenAI: {}", url);
            
            // 创建支持流式响应的客户端
            OkHttpClient streamClient = httpClient.newBuilder()
                    .readTimeout(0, TimeUnit.SECONDS)
                    .build();
            
            Call call = streamClient.newCall(httpRequest);
            
            try (Response response = call.execute()) {
                if (!response.isSuccessful()) {
                    String errorBody = response.body() != null ? response.body().string() : "";
                    logger.error("OpenAI流式请求失败: {} - {}", response.code(), errorBody);
                    emitter.completeWithError(new LlmException("OpenAI流式请求失败: " + errorBody));
                    return;
                }
                
                ResponseBody body = response.body();
                if (body == null) {
                    emitter.completeWithError(new LlmException("响应体为空"));
                    return;
                }
                
                // 逐行读取SSE数据
                BufferedReader reader = new BufferedReader(new StringReader(body.string()));
                String line;
                
                while ((line = reader.readLine()) != null) {
                    if (line.startsWith("data: ")) {
                        String data = line.substring(6);
                        
                        if ("[DONE]".equals(data)) {
                            emitter.complete();
                            break;
                        }
                        
                        try {
                            ChatResponse chunk = objectMapper.readValue(data, ChatResponse.class);
                            chunk.setProvider(getName());
                            emitter.send(SseEmitter.event().data(chunk));
                        } catch (Exception e) {
                            logger.warn("解析SSE数据失败: {}", data, e);
                        }
                    }
                }
                
            } catch (Exception e) {
                logger.error("OpenAI流式请求异常", e);
                emitter.completeWithError(e);
            }
            
        } catch (Exception e) {
            logger.error("OpenAI流式请求准备失败", e);
            emitter.completeWithError(e);
        }
    }
}
