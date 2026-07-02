package com.example.psychology.springai.demo;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AgentDemoService {
    private final ChatClient chatClient;
    private final RagKnowledgeStore knowledgeStore;
    private final FunctionCallingDemoTools tools;
    private final String model;
    private final String apiKey;

    public AgentDemoService(ChatClient.Builder chatClientBuilder,
                            RagKnowledgeStore knowledgeStore,
                            FunctionCallingDemoTools tools,
                            @Value("${spring.ai.openai.chat.options.model:deepseek-chat}") String model,
                            @Value("${spring.ai.openai.api-key:}") String apiKey) {
        this.chatClient = chatClientBuilder.build();
        this.knowledgeStore = knowledgeStore;
        this.tools = tools;
        this.model = model;
        this.apiKey = apiKey;
    }

    public CodeDemoResponse run(String task) {
        Instant start = Instant.now();
        String traceId = UUID.randomUUID().toString();
        String userTask = StringUtils.hasText(task)
                ? task.trim()
                : "我想学习 Spring AI 的 RAG，同时帮我查订单 10086。";

        List<RagKnowledgeStore.KnowledgeDocument> knowledge = knowledgeStore.search(userTask, 2);
        String context = knowledge.stream()
                .map(doc -> "[" + doc.getId() + "] " + doc.getContent())
                .collect(Collectors.joining("\n"));

        String reply;
        if (hasRealApiKey()) {
            reply = chatClient.prompt()
                    .system("你是一个 Java 企业应用 Agent。你可以基于知识库上下文回答，也可以在需要业务数据时调用工具。")
                    .user("traceId: " + traceId + "\n知识库上下文：\n" + context + "\n\n用户任务：" + userTask)
                    .tools(tools)
                    .call()
                    .content();
        } else {
            String toolResult = userTask.contains("订单") ? tools.queryOrderStatus("10086") : "本轮没有触发业务工具。";
            reply = "这里是本地 Agent 编排演示：\n"
                    + "先检索知识库，再判断是否要调用业务工具，最后合并结果。\n\n"
                    + "知识库上下文：\n" + context + "\n\n"
                    + "工具结果：\n" + toolResult;
        }

        long elapsedMs = Duration.between(start, Instant.now()).toMillis();
        CodeDemoResponse response = new CodeDemoResponse("Agent 编排", "agent", model, reply, hasRealApiKey());
        response.getSteps().add("1. 接收用户任务，生成 traceId");
        response.getSteps().add("2. 先做 RAG 检索，拿到知识上下文");
        response.getSteps().add("3. 判断是否需要调用业务工具");
        response.getSteps().add("4. 调用大模型合并知识、工具结果和最终回复");
        response.getSteps().add("5. 返回 traceId、耗时、检索来源、可用工具等观测数据");
        response.getDetails().put("traceId", traceId);
        response.getDetails().put("elapsedMs", elapsedMs);
        response.getDetails().put("retrievedDocuments", knowledge);
        response.getDetails().put("availableTools", Arrays.asList("query_order_status", "create_support_ticket", "query_member_level"));
        return response;
    }

    private boolean hasRealApiKey() {
        return StringUtils.hasText(apiKey) && !"demo-key-placeholder".equals(apiKey);
    }
}
