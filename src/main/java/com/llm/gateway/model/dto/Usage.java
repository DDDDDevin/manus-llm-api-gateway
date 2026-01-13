package com.llm.gateway.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Token使用统计
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Usage {
    
    /**
     * 提示词token数
     */
    @JsonProperty("prompt_tokens")
    private Integer promptTokens;
    
    /**
     * 完成token数
     */
    @JsonProperty("completion_tokens")
    private Integer completionTokens;
    
    /**
     * 总token数
     */
    @JsonProperty("total_tokens")
    private Integer totalTokens;
}
