# Spring AI 代码阅读指南

这份代码是专门给 IDEA 阅读和调试整理的，包路径：

```text
src/main/java/com/example/psychology/springai/demo
```

## 推荐阅读顺序

1. `LlmChatDemoService`

   看最基础的大模型调用：

   ```java
   chatClient.prompt()
       .system("...")
       .user("...")
       .call()
       .content();
   ```

2. `RagDemoService` + `RagKnowledgeStore`

   看 RAG 的最小链路：

   ```text
   用户问题 -> 检索知识库 -> 拼接上下文 -> 调用大模型 -> 返回答案
   ```

   当前用内存知识库方便阅读。真实项目可以把 `RagKnowledgeStore` 替换成 PGVector、Milvus、Redis、Qdrant、Elasticsearch 等向量库。

3. `FunctionCallingDemoTools`

   看 Spring AI 怎么把 Java 方法暴露给模型：

   ```java
   @Tool(name = "query_order_status", description = "根据订单号查询订单状态。")
   public String queryOrderStatus(@ToolParam(description = "订单号") String orderNo) {
       return "...";
   }
   ```

4. `FunctionCallingDemoService`

   看调用模型时怎么注册工具：

   ```java
   chatClient.prompt()
       .system("...")
       .user(userMessage)
       .tools(tools)
       .call()
       .content();
   ```

5. `AgentDemoService`

   看 Agent 编排的基本形态：

   ```text
   任务 -> traceId -> RAG 检索 -> 工具调用 -> 大模型汇总 -> 观测数据
   ```

6. `SpringAiCodeDemoController`

   看所有 demo 的接口入口。

## 接口

启动项目后可以请求：

```text
POST /api/spring-ai/code-demo/llm-chat
POST /api/spring-ai/code-demo/rag
POST /api/spring-ai/code-demo/function-calling
POST /api/spring-ai/code-demo/agent
```

请求体：

```json
{
  "message": "我想学习 Spring AI 的 RAG，同时帮我查订单 10086"
}
```

## API Key

当前项目读取：

```text
DEEPSEEK_API_KEY
DEEPSEEK_BASE_URL
DEEPSEEK_MODEL
```

没有配置 Key 时，demo 会走本地兜底逻辑，方便你直接看代码和接口返回；配置 Key 后，会走真实大模型调用。
