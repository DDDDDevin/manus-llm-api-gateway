package com.llm.gateway.model.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.llm.gateway.model.dto.Message;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 聊天请求对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChatRequest {
    
    /**
     * 模型名称
     */
    @NotNull(message = "模型名称不能为空")
    private String model;
    
    /**
     * 消息列表
     */
    @NotEmpty(message = "消息列表不能为空")
    private List<Message> messages;
    
    /**
     * 温度参数 0-2
     */
    private Double temperature;
    
    /**
     * 最大token数
     */
    @JsonProperty("max_tokens")
    private Integer maxTokens;
    
    /**
     * 是否流式响应
     */
    private Boolean stream;
    
    /**
     * Top P采样
     */
    @JsonProperty("top_p")
    private Double topP;
    
    /**
     * 频率惩罚 -2.0 到 2.0
     */
    @JsonProperty("frequency_penalty")
    private Double frequencyPenalty;
    
    /**
     * 存在惩罚 -2.0 到 2.0
     */
    @JsonProperty("presence_penalty")
    private Double presencePenalty;
    
    /**
     * 停止序列
     */
    private List<String> stop;
    
    /**
     * 指定提供商(可选,不指定则自动路由)
     */
    private String provider;
    
    /**
     * 用户标识
     */
    private String user;

    /**
     * 用户标识
     */
    private Boolean enable_thinking;
}
