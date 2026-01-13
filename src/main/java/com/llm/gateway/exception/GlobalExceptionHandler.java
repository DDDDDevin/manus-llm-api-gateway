package com.llm.gateway.exception;

import com.llm.gateway.model.response.ChatResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 全局异常处理器
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    /**
     * 处理LLM异常
     */
    @ExceptionHandler(LlmException.class)
    public ResponseEntity<ChatResponse> handleLlmException(LlmException e) {
        logger.error("LLM异常: {}", e.getMessage(), e);
        
        ChatResponse.ErrorInfo error = ChatResponse.ErrorInfo.builder()
                .message(e.getMessage())
                .code(e.getCode())
                .type(e.getType())
                .build();
        
        ChatResponse response = ChatResponse.builder()
                .error(error)
                .build();
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
    
    /**
     * 处理参数校验异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ChatResponse> handleValidationException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        
        logger.error("参数校验失败: {}", message);
        
        ChatResponse.ErrorInfo error = ChatResponse.ErrorInfo.builder()
                .message(message)
                .code("invalid_request")
                .type("validation_error")
                .build();
        
        ChatResponse response = ChatResponse.builder()
                .error(error)
                .build();
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
    
    /**
     * 处理其他异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ChatResponse> handleException(Exception e) {
        logger.error("系统异常: {}", e.getMessage(), e);
        
        ChatResponse.ErrorInfo error = ChatResponse.ErrorInfo.builder()
                .message("服务器内部错误: " + e.getMessage())
                .code("internal_error")
                .type("system_error")
                .build();
        
        ChatResponse response = ChatResponse.builder()
                .error(error)
                .build();
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
