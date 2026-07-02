# Spring AI 智能客服与心理测试 Demo

这是一个基于 Spring Boot 3 和 Spring AI 的演示项目，包含心理测试、智能客服、DeepSeek/OpenAI 兼容接口调用、RAG 知识库问答、Tool Calling 和 Agent 编排示例。

未配置 API Key 时，项目会使用本地演示逻辑，方便先查看完整流程；配置环境变量后，可以切换为真实大模型回复。

## 启动项目

```bash
mvn spring-boot:run
```

打开浏览器访问：

```text
http://localhost:8080
```

## 配置大模型

默认读取环境变量：

```bash
DEEPSEEK_API_KEY=你的Key
DEEPSEEK_BASE_URL=https://api.deepseek.com
DEEPSEEK_MODEL=deepseek-chat
```

也兼容通用 OpenAI 风格配置：

```bash
AI_API_KEY=你的Key
AI_BASE_URL=https://api.openai.com/v1/chat/completions
AI_MODEL=gpt-4o-mini
```

## 主要页面

- `/`：心理测试页面
- `/agent.html`：Spring AI Agent 演示页面
- `/spring-ai-ecosystem.html`：Spring AI 生态能力演示页面

## 主要接口

- `GET /api/questions`：获取心理测试题目
- `POST /api/analyze`：提交答案并生成分析
- `POST /api/support/chat`：智能客服对话
- `POST /api/deepseek/chat`：DeepSeek 对话演示
- `POST /api/agent/chat`：Agent 工具调用演示
- `POST /api/spring-ai/*`：Spring AI 能力演示接口

## 项目能力

- Spring AI 接入大模型
- DeepSeek/OpenAI 兼容接口配置
- 多轮智能客服
- RAG 知识库问答
- Tool Calling 工具调用
- Agent 编排演示
- 本地兜底逻辑，未配置 Key 也能运行
