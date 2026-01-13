# 通用大模型API对接服务 (LLM API Gateway)

## 概述

本项目是一个使用Java和Spring Boot实现的通用大模型API对接服务。它旨在提供一个统一的、可扩展的中间层,用于管理和调用各种大型语言模型(LLM)的API。通过简单的配置,您可以轻松地集成和切换不同的模型提供商,如OpenAI、Claude、Gemini以及其他兼容OpenAI接口的自定义模型。

## 核心功能

- **统一API接口**: 对外提供与OpenAI兼容的RESTful API,简化客户端调用逻辑。
- **多提供商支持**: 通过配置文件动态支持多个LLM提供商。
- **灵活的路由策略**: 内置多种路由策略,如优先级、轮询和随机,可根据需求选择最合适的模型。
- **自动重试机制**: 在请求失败时自动进行重试,提高服务的健壮性。
- **流式响应 (SSE)**: 完全支持流式聊天,实现打字机效果。
- **可扩展设计**: 采用策略和工厂模式,方便添加新的LLM提供商。
- **配置简单**: 使用YAML文件进行集中配置,清晰易懂。

## 技术栈

- **后端框架**: Spring Boot 3.x
- **编程语言**: Java 17
- **HTTP客户端**: OkHttp
- **构建工具**: Maven

## 快速开始

### 1. 环境要求

- JDK 17或更高版本
- Maven 3.6或更高版本

### 2. 配置

打开 `src/main/resources/application.yml` 文件,根据您的需求配置LLM提供商。

```yaml
llm:
  providers:
    # OpenAI配置
    - name: openai
      type: openai
      api-key: ${OPENAI_API_KEY:sk-your-openai-key} # 推荐使用环境变量
      base-url: https://api.openai.com/v1
      enabled: true
      priority: 1
      models:
        - gpt-4
        - gpt-3.5-turbo

    # Claude配置
    - name: claude
      type: claude
      api-key: ${CLAUDE_API_KEY:sk-ant-your-claude-key}
      base-url: https://api.anthropic.com
      enabled: false # 默认禁用,需要时改为true
      priority: 2
      models:
        - claude-3-opus-20240229

  # 路由配置
  routing:
    strategy: priority  # 可选: priority, round-robin, random
    retry-enabled: true
    retry-times: 2
```

**重要提示**: 
- 建议通过环境变量 (如 `OPENAI_API_KEY`) 来设置API密钥,而不是直接写在配置文件中。
- `priority` 值越小,优先级越高。

### 3. 构建和运行

在项目根目录下执行以下命令:

```bash
# 构建项目
mvn clean package

# 运行应用
java -jar target/llm-api-gateway-1.0.0.jar
```

服务启动后,将监听 `8080` 端口。

## API 使用说明

### 1. 同步聊天接口

此接口用于一次性获取完整的模型响应。

- **URL**: `POST /api/chat`
- **Content-Type**: `application/json`

**请求示例**:

```json
{
  "model": "gpt-4",
  "messages": [
    {"role": "system", "content": "You are a helpful assistant."},
    {"role": "user", "content": "你好,请介绍一下自己。"}
  ],
  "temperature": 0.7,
  "max_tokens": 500
}
```

**说明**:
- `model`: 您想调用的模型名称。服务会根据此名称自动查找支持该模型的提供商。
- `provider` (可选): 如果您想强制使用某个提供商,可以在请求体中加入 `"provider": "openai"`。

**响应示例**:

```json
{
  "id": "chatcmpl-xxx",
  "object": "chat.completion",
  "created": 1677652288,
  "model": "gpt-4",
  "provider": "openai",
  "choices": [
    {
      "index": 0,
      "message": {
        "role": "assistant",
        "content": "你好!我是一个由Java实现的通用大模型API网关..."
      },
      "finish_reason": "stop"
    }
  ],
  "usage": {
    "prompt_tokens": 20,
    "completion_tokens": 50,
    "total_tokens": 70
  }
}
```

### 2. 流式聊天接口

此接口用于实时获取模型的流式输出,适用于需要“打字机”效果的场景。

- **URL**: `POST /api/chat/stream`
- **Content-Type**: `application/json`
- **Accept**: `text/event-stream`

**请求示例** (与同步接口相同,但需确保客户端能处理SSE):

```json
{
  "model": "gpt-3.5-turbo",
  "messages": [
    {"role": "user", "content": "写一首关于春天的短诗。"}
  ]
}
```

**响应格式** (Server-Sent Events):

```
data: {"id":"...","choices":[{"delta":{"content":"春"}}],"provider":"openai"}

data: {"id":"...","choices":[{"delta":{"content":"风"}}],"provider":"openai"}

data: {"id":"...","choices":[{"delta":{"content":"拂"}}],"provider":"openai"}

data: {"id":"...","choices":[{"delta":{"content":"面"}}],"provider":"openai"}

...

data: [DONE]
```

## 如何扩展

要添加一个新的LLM提供商,您需要:

1. **创建提供商实现类**: 在 `com.llm.gateway.service.provider` 包下创建一个新类,继承 `AbstractLlmProvider` 并实现 `LlmProvider` 接口中的 `chat` 和 `chatStream` 方法。
2. **处理API格式差异**: 如果新提供商的API格式与OpenAI不同,您需要编写适配器逻辑进行转换(可参考 `ClaudeProvider` 的实现)。
3. **注册提供商**: 在 `ProviderFactory` 的 `createProvider` 方法中,添加一个 `case` 来实例化您的新提供商。
4. **添加配置**: 在 `application.yml` 中为新提供商添加配置项。

## 项目结构

```
llm-api-gateway/
├── src/main/java/com/llm/gateway/   # Java源代码
│   ├── config/                     # Spring配置
│   ├── controller/                 # API控制器
│   ├── service/                    # 核心服务与提供商实现
│   ├── model/                      # 数据模型
│   └── exception/                  # 异常处理
├── src/main/resources/             # 资源文件
│   └── application.yml             # 配置文件
├── pom.xml                         # Maven配置
└── README.md                       # 本文档
```
