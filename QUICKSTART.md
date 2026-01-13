# 快速启动指南

## 第一步: 环境准备

确保您的开发环境已安装:

- **JDK 17或更高版本**
  ```bash
  java -version
  ```

- **Maven 3.6或更高版本**
  ```bash
  mvn -version
  ```

## 第二步: 配置API密钥

### 方式一: 使用环境变量 (推荐)

在启动应用前,设置环境变量:

**Linux/Mac:**
```bash
export OPENAI_API_KEY="sk-your-actual-openai-key"
export CLAUDE_API_KEY="sk-ant-your-actual-claude-key"
```

**Windows (CMD):**
```cmd
set OPENAI_API_KEY=sk-your-actual-openai-key
set CLAUDE_API_KEY=sk-ant-your-actual-claude-key
```

**Windows (PowerShell):**
```powershell
$env:OPENAI_API_KEY="sk-your-actual-openai-key"
$env:CLAUDE_API_KEY="sk-ant-your-actual-claude-key"
```

### 方式二: 直接修改配置文件

编辑 `src/main/resources/application.yml`,将 `api-key` 字段的值替换为您的实际密钥:

```yaml
llm:
  providers:
    - name: openai
      api-key: sk-your-actual-openai-key  # 替换这里
```

**注意**: 不推荐将密钥直接写入配置文件,尤其是在代码需要提交到版本控制系统时。

## 第三步: 构建项目

在项目根目录下执行:

```bash
mvn clean package
```

构建成功后,会在 `target/` 目录下生成 `llm-api-gateway-1.0.0.jar` 文件。

## 第四步: 启动服务

```bash
java -jar target/llm-api-gateway-1.0.0.jar
```

看到以下输出表示启动成功:

```
===========================================
LLM API Gateway 启动成功!
API文档: http://localhost:8080/api/chat
===========================================
```

## 第五步: 测试API

### 使用curl测试同步接口

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{
    "model": "gpt-3.5-turbo",
    "messages": [
      {"role": "user", "content": "你好,请介绍一下自己"}
    ],
    "temperature": 0.7,
    "max_tokens": 200
  }'
```

### 使用curl测试流式接口

```bash
curl -X POST http://localhost:8080/api/chat/stream \
  -H "Content-Type: application/json" \
  -H "Accept: text/event-stream" \
  -d '{
    "model": "gpt-3.5-turbo",
    "messages": [
      {"role": "user", "content": "写一首关于春天的短诗"}
    ]
  }'
```

### 使用Postman测试

1. 创建一个新的POST请求,URL为 `http://localhost:8080/api/chat`
2. 在Headers中添加 `Content-Type: application/json`
3. 在Body中选择raw和JSON,粘贴以下内容:
   ```json
   {
     "model": "gpt-3.5-turbo",
     "messages": [
       {"role": "user", "content": "你好"}
     ]
   }
   ```
4. 点击Send发送请求

## 常见问题

### 1. 端口被占用

如果8080端口已被占用,可以在 `application.yml` 中修改:

```yaml
server:
  port: 8081  # 改为其他端口
```

### 2. 提供商初始化失败

检查日志中是否有 "初始化提供商失败" 的错误信息。常见原因:
- API密钥配置错误
- 网络连接问题
- 提供商类型拼写错误

### 3. 模型不支持

确保您请求的模型名称在配置文件的 `models` 列表中,或者该提供商的 `models` 列表为空(表示支持所有模型)。

## 高级配置

### 切换路由策略

在 `application.yml` 中修改路由策略:

```yaml
llm:
  routing:
    strategy: round-robin  # 可选: priority, round-robin, random
```

### 启用/禁用重试

```yaml
llm:
  routing:
    retry-enabled: false  # 禁用重试
    retry-times: 3        # 或调整重试次数
```

### 添加多个提供商

您可以在 `providers` 列表中添加多个相同类型的提供商(例如多个OpenAI兼容的API):

```yaml
llm:
  providers:
    - name: openai-official
      type: openai
      api-key: sk-xxx
      base-url: https://api.openai.com/v1
      enabled: true
      priority: 1
    
    - name: openai-proxy
      type: openai
      api-key: sk-yyy
      base-url: https://your-proxy.com/v1
      enabled: true
      priority: 2
```

## 下一步

- 阅读完整的 [README.md](README.md) 了解更多功能
- 查看 [architecture.md](architecture.md) 了解系统架构
- 根据需要扩展新的LLM提供商
