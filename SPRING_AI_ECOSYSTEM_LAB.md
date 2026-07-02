# Spring AI 生态实验台

这个项目已经把 Spring AI 的 6 个核心层次做成可运行接口和页面。

访问页面：

```text
http://localhost:8080/spring-ai-ecosystem.html
```

接口入口：

```text
GET  /api/spring-ai/ecosystem/layers
POST /api/spring-ai/ecosystem/model-access
POST /api/spring-ai/ecosystem/chat-client
POST /api/spring-ai/ecosystem/structured-output
POST /api/spring-ai/ecosystem/rag
POST /api/spring-ai/ecosystem/tool-calling
POST /api/spring-ai/ecosystem/mcp-agent-observability
```

## 6 层对应关系

1. 模型接入层：读取 `spring.ai.openai.*` 配置，通过 OpenAI-compatible 协议连接 DeepSeek。
2. ChatClient 应用层：用 `ChatClient` 统一组织 system prompt、user prompt 和模型调用。
3. Prompt 与结构化输出：把文本分析结果落到 `ProfileInsight` Java DTO。
4. RAG 知识库层：用内置知识片段演示检索、拼上下文、生成回答的链路。
5. Tool Calling：复用 `AgentToolBox`，演示模型或本地编排调用 Java 方法。
6. MCP、Agent 与可观测性：返回 `traceId`、耗时、工具注册表等生产化字段。

没有配置 `DEEPSEEK_API_KEY` 时，接口会走本地演示模式；配置后，模型接入、ChatClient、RAG、Tool Calling 等接口会优先调用真实模型。
