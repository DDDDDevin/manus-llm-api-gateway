package com.llm.gateway.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 响应选项
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Choice {
    
    /**
     * 选项索引
     */
    private Integer index;
    
    /**
     * 消息内容
     */
    private Message message;
    
    /**
     * 结束原因: stop, length, content_filter, null
     */
    @JsonProperty("finish_reason")
    private String finishReason;
    
    /**
     * 流式响应的增量内容
     */
    private Message delta;
}
