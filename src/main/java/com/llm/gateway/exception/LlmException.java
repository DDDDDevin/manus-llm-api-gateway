package com.llm.gateway.exception;

import lombok.Getter;

/**
 * LLM服务异常
 */
@Getter
public class LlmException extends RuntimeException {
    
    private final String code;
    private final String type;
    
    public LlmException(String message) {
        super(message);
        this.code = "internal_error";
        this.type = "llm_error";
    }
    
    public LlmException(String message, String code) {
        super(message);
        this.code = code;
        this.type = "llm_error";
    }
    
    public LlmException(String message, String code, String type) {
        super(message);
        this.code = code;
        this.type = type;
    }
    
    public LlmException(String message, Throwable cause) {
        super(message, cause);
        this.code = "internal_error";
        this.type = "llm_error";
    }
}
