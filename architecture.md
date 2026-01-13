# 通用大模型API对接服务架构设计

## 系统概述

本项目实现一个通用的大模型API对接服务(LLM API Gateway),支持对接多种大模型提供商(OpenAI、Claude、Gemini、国内大模型等),对外提供统一的调用接口。

## 核心功能

1. **统一接口层**: 提供标准化的REST API接口
2. **多提供商支持**: 支持配置多个大模型提供商
3. **策略路由**: 支持负载均衡、故障转移、优先级路由
4. **配置管理**: 支持YAML/Properties配置文件
5. **流式响应**: 支持SSE(Server-Sent Events)流式输出
6. **错误处理**: 统一的异常处理和重试机制

## 技术栈

- **框架**: Spring Boot 3.x
- **HTTP客户端**: OkHttp / RestTemplate
- **配置**: Spring Configuration Properties
- **JSON处理**: Jackson
- **日志**: SLF4J + Logback
- **构建工具**: Maven

## 项目结构

```
llm-api-gateway/
├── src/main/java/com/llm/gateway/
│   ├── LlmGatewayApplication.java          # 启动类
│   ├── config/                              # 配置类
│   │   ├── LlmProviderConfig.java          # 提供商配置
│   │   └── HttpClientConfig.java           # HTTP客户端配置
│   ├── controller/                          # 控制器
│   │   └── LlmApiController.java           # API接口
│   ├── service/                             # 服务层
│   │   ├── LlmService.java                 # 服务接口
│   │   ├── LlmServiceImpl.java             # 服务实现
│   │   └── provider/                        # 提供商实现
│   │       ├── LlmProvider.java            # 提供商接口
│   │       ├── OpenAIProvider.java         # OpenAI实现
│   │       ├── ClaudeProvider.java         # Claude实现
│   │       └── GeminiProvider.java         # Gemini实现
│   ├── model/                               # 数据模型
│   │   ├── request/                         # 请求模型
│   │   │   └── ChatRequest.java
│   │   ├── response/                        # 响应模型
│   │   │   └── ChatResponse.java
│   │   └── dto/                             # DTO
│   │       ├── Message.java
│   │       └── Choice.java
│   ├── strategy/                            # 路由策略
│   │   ├── RoutingStrategy.java            # 策略接口
│   │   ├── RoundRobinStrategy.java         # 轮询策略
│   │   └── PriorityStrategy.java           # 优先级策略
│   └── exception/                           # 异常处理
│       ├── LlmException.java               # 自定义异常
│       └── GlobalExceptionHandler.java     # 全局异常处理
├── src/main/resources/
│   ├── application.yml                      # 应用配置
│   └── application-providers.yml            # 提供商配置
└── pom.xml                                  # Maven配置
```

## 核心设计模式

### 1. 策略模式
不同的大模型提供商实现统一的`LlmProvider`接口,通过策略模式动态选择提供商。

### 2. 工厂模式
使用工厂模式创建不同的提供商实例。

### 3. 适配器模式
将各提供商的不同API格式适配为统一的内部模型。

## API设计

### 统一请求格式
```json
{
  "model": "gpt-4",
  "messages": [
    {"role": "user", "content": "Hello"}
  ],
  "temperature": 0.7,
  "max_tokens": 1000,
  "stream": false,
  "provider": "openai"
}
```

### 统一响应格式
```json
{
  "id": "chatcmpl-123",
  "object": "chat.completion",
  "created": 1677652288,
  "model": "gpt-4",
  "provider": "openai",
  "choices": [
    {
      "index": 0,
      "message": {
        "role": "assistant",
        "content": "Hello! How can I help you?"
      },
      "finish_reason": "stop"
    }
  ],
  "usage": {
    "prompt_tokens": 10,
    "completion_tokens": 20,
    "total_tokens": 30
  }
}
```

## 配置示例

```yaml
llm:
  providers:
    - name: openai
      type: openai
      api-key: sk-xxx
      base-url: https://api.openai.com/v1
      enabled: true
      priority: 1
      models:
        - gpt-4
        - gpt-3.5-turbo
    - name: claude
      type: claude
      api-key: sk-ant-xxx
      base-url: https://api.anthropic.com
      enabled: true
      priority: 2
      models:
        - claude-3-opus
        - claude-3-sonnet
  routing:
    strategy: priority  # priority, round-robin, random
    retry-enabled: true
    retry-times: 3
```
