# API测试请求示例

本文档提供了各种场景下的API测试请求示例。

## 1. 基础聊天请求

### 简单对话

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{
    "model": "gpt-3.5-turbo",
    "messages": [
      {"role": "user", "content": "你好"}
    ]
  }'
```

### 带系统提示词的对话

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{
    "model": "gpt-4",
    "messages": [
      {"role": "system", "content": "你是一个专业的Python编程助手"},
      {"role": "user", "content": "如何读取JSON文件?"}
    ],
    "temperature": 0.3,
    "max_tokens": 500
  }'
```

### 多轮对话

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{
    "model": "gpt-3.5-turbo",
    "messages": [
      {"role": "user", "content": "什么是机器学习?"},
      {"role": "assistant", "content": "机器学习是人工智能的一个分支..."},
      {"role": "user", "content": "它有哪些应用?"}
    ]
  }'
```

## 2. 参数调整示例

### 控制创造性 (temperature)

```bash
# 低temperature: 更确定性的输出
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{
    "model": "gpt-3.5-turbo",
    "messages": [
      {"role": "user", "content": "什么是量子计算?"}
    ],
    "temperature": 0.1
  }'

# 高temperature: 更有创造性的输出
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{
    "model": "gpt-3.5-turbo",
    "messages": [
      {"role": "user", "content": "写一个科幻故事的开头"}
    ],
    "temperature": 1.5
  }'
```

### 限制输出长度

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{
    "model": "gpt-3.5-turbo",
    "messages": [
      {"role": "user", "content": "用一句话介绍人工智能"}
    ],
    "max_tokens": 50
  }'
```

### 使用停止序列

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{
    "model": "gpt-3.5-turbo",
    "messages": [
      {"role": "user", "content": "列出三种编程语言"}
    ],
    "stop": ["\n4.", "第四"]
  }'
```

## 3. 指定提供商

### 强制使用特定提供商

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{
    "model": "gpt-4",
    "provider": "openai",
    "messages": [
      {"role": "user", "content": "你好"}
    ]
  }'
```

### 使用Claude模型

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{
    "model": "claude-3-sonnet-20240229",
    "provider": "claude",
    "messages": [
      {"role": "user", "content": "解释一下递归算法"}
    ]
  }'
```

## 4. 流式响应

### 基础流式请求

```bash
curl -X POST http://localhost:8080/api/chat/stream \
  -H "Content-Type: application/json" \
  -H "Accept: text/event-stream" \
  -d '{
    "model": "gpt-3.5-turbo",
    "messages": [
      {"role": "user", "content": "写一首关于秋天的诗"}
    ]
  }'
```

### 流式请求 + 参数调整

```bash
curl -X POST http://localhost:8080/api/chat/stream \
  -H "Content-Type: application/json" \
  -H "Accept: text/event-stream" \
  -d '{
    "model": "gpt-4",
    "messages": [
      {"role": "system", "content": "你是一个故事作家"},
      {"role": "user", "content": "讲一个关于勇气的故事"}
    ],
    "temperature": 0.8,
    "max_tokens": 1000
  }'
```

## 5. 实际应用场景

### 代码生成

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{
    "model": "gpt-4",
    "messages": [
      {"role": "system", "content": "你是一个专业的Java开发者"},
      {"role": "user", "content": "写一个快速排序的Java实现"}
    ],
    "temperature": 0.2
  }'
```

### 文本摘要

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{
    "model": "gpt-3.5-turbo",
    "messages": [
      {"role": "system", "content": "你是一个专业的文本摘要助手"},
      {"role": "user", "content": "请总结以下文章的主要内容:\n\n[这里放入长文本]"}
    ],
    "max_tokens": 200
  }'
```

### 翻译

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{
    "model": "gpt-3.5-turbo",
    "messages": [
      {"role": "system", "content": "你是一个专业的翻译助手"},
      {"role": "user", "content": "将以下英文翻译成中文: Hello, how are you today?"}
    ],
    "temperature": 0.3
  }'
```

### 问答系统

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{
    "model": "gpt-4",
    "messages": [
      {"role": "system", "content": "你是一个知识渊博的助手,请基于提供的上下文回答问题"},
      {"role": "user", "content": "上下文: Spring Boot是一个Java框架...\n\n问题: 什么是Spring Boot?"}
    ]
  }'
```

## 6. Python客户端示例

```python
import requests
import json

def chat_completion(messages, model="gpt-3.5-turbo", provider=None):
    url = "http://localhost:8080/api/chat"
    
    payload = {
        "model": model,
        "messages": messages
    }
    
    if provider:
        payload["provider"] = provider
    
    response = requests.post(
        url,
        headers={"Content-Type": "application/json"},
        json=payload
    )
    
    return response.json()

# 使用示例
messages = [
    {"role": "user", "content": "你好,请介绍一下自己"}
]

result = chat_completion(messages)
print(result["choices"][0]["message"]["content"])
```

### Python流式客户端示例

```python
import requests
import json

def chat_stream(messages, model="gpt-3.5-turbo"):
    url = "http://localhost:8080/api/chat/stream"
    
    payload = {
        "model": model,
        "messages": messages
    }
    
    response = requests.post(
        url,
        headers={
            "Content-Type": "application/json",
            "Accept": "text/event-stream"
        },
        json=payload,
        stream=True
    )
    
    for line in response.iter_lines():
        if line:
            line = line.decode('utf-8')
            if line.startswith('data: '):
                data = line[6:]
                if data == '[DONE]':
                    break
                try:
                    chunk = json.loads(data)
                    if chunk.get("choices"):
                        delta = chunk["choices"][0].get("delta", {})
                        content = delta.get("content", "")
                        if content:
                            print(content, end='', flush=True)
                except json.JSONDecodeError:
                    pass

# 使用示例
messages = [
    {"role": "user", "content": "写一首关于春天的诗"}
]

chat_stream(messages)
```

## 7. JavaScript客户端示例

```javascript
// 同步请求
async function chatCompletion(messages, model = "gpt-3.5-turbo") {
  const response = await fetch("http://localhost:8080/api/chat", {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify({
      model: model,
      messages: messages
    })
  });
  
  return await response.json();
}

// 使用示例
const messages = [
  { role: "user", content: "你好" }
];

chatCompletion(messages).then(result => {
  console.log(result.choices[0].message.content);
});

// 流式请求
async function chatStream(messages, model = "gpt-3.5-turbo") {
  const response = await fetch("http://localhost:8080/api/chat/stream", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      "Accept": "text/event-stream"
    },
    body: JSON.stringify({
      model: model,
      messages: messages
    })
  });
  
  const reader = response.body.getReader();
  const decoder = new TextDecoder();
  
  while (true) {
    const { done, value } = await reader.read();
    if (done) break;
    
    const text = decoder.decode(value);
    const lines = text.split('\n');
    
    for (const line of lines) {
      if (line.startsWith('data: ')) {
        const data = line.substring(6);
        if (data === '[DONE]') return;
        
        try {
          const chunk = JSON.parse(data);
          const content = chunk.choices?.[0]?.delta?.content;
          if (content) {
            process.stdout.write(content);
          }
        } catch (e) {
          // 忽略解析错误
        }
      }
    }
  }
}
```
