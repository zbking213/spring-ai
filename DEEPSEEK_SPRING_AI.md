# Spring AI + DeepSeek

这个项目已经接入 Spring AI，并通过 OpenAI 兼容客户端调用 DeepSeek。

## 启动

Windows PowerShell:

```powershell
$env:JAVA_HOME="D:\Java\jdk-17"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
$env:DEEPSEEK_API_KEY="你的 DeepSeek API Key"
$env:DEEPSEEK_MODEL="deepseek-chat"
mvn spring-boot:run
```

## 调用接口

```powershell
Invoke-RestMethod `
  -Uri "http://localhost:8080/api/ai/deepseek/chat" `
  -Method Post `
  -ContentType "application/json; charset=utf-8" `
  -Body '{"message":"用三句话解释 Spring AI 能做什么"}'
```

接口地址:

```text
POST /api/ai/deepseek/chat
```

请求体:

```json
{
  "message": "用三句话解释 Spring AI 能做什么",
  "systemPrompt": "你是一个 Java AI 应用开发导师"
}
```

`systemPrompt` 可以不传。默认会使用面向 Java 后端程序员的中文助手提示词。

## 配置

核心配置在 `src/main/resources/application.yml`:

```yaml
spring:
  ai:
    openai:
      api-key: ${DEEPSEEK_API_KEY:${AI_API_KEY:demo-key-placeholder}}
      base-url: ${DEEPSEEK_BASE_URL:https://api.deepseek.com}
      chat:
        options:
          model: ${DEEPSEEK_MODEL:deepseek-chat}
          temperature: ${DEEPSEEK_TEMPERATURE:0.7}
```

DeepSeek 兼容 OpenAI Chat Completions，所以这里使用 Spring AI 的 OpenAI starter 来接入。
