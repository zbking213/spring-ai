# Spring AI Agent Demo

这个项目新增了一个最小可跑的 Agent:

```text
用户问题 -> 大模型理解 -> Spring AI Tool Calling -> 调用 Java 工具 -> 汇总回答
```

## 接口

```text
POST /api/ai/agent/chat
```

浏览器演示页:

```text
http://localhost:8080/agent.html
```

请求示例:

```json
{
  "message": "Java 后端怎么学习 Agent 和知识库？",
  "scene": "AI 学习助手"
}
```

PowerShell 调用:

```powershell
Invoke-RestMethod `
  -Uri "http://localhost:8080/api/ai/agent/chat" `
  -Method Post `
  -ContentType "application/json; charset=utf-8" `
  -Body '{"message":"Java 后端怎么学习 Agent 和知识库？","scene":"AI 学习助手"}'
```

## 已实现工具

- `get_psychology_test_summary`: 查询心理测评产品信息
- `create_support_ticket`: 创建演示客服工单
- `explain_ai_learning_path`: 生成 Java 后端转 AI 应用学习路线

## 运行模式

没有配置 `DEEPSEEK_API_KEY` 时，接口会走本地演示 Agent，方便先看流程。

配置 `DEEPSEEK_API_KEY` 后，接口会走 Spring AI Tool Calling，让 DeepSeek 自己判断是否调用 Java 工具。

## 关键代码

- `AgentController`: 对外接口
- `AgentService`: Agent 编排
- `AgentToolBox`: Java 工具箱，方法上使用 `@Tool`
- `AgentChatRequest` / `AgentChatResponse`: 请求和响应对象

## 后续可以扩展

- 接数据库工具：查用户、查订单、查工单
- 接知识库工具：文档切分、Embedding、向量检索、引用来源
- 接本体/知识图谱：用实体、关系、规则描述业务
- 接 MCP：把 Java 工具暴露给更多 AI 客户端
