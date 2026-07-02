package com.example.psychology.service;

import com.example.psychology.model.AgentChatRequest;
import com.example.psychology.model.AgentChatResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Service
public class AgentService {
    private static final String SYSTEM_PROMPT = "你是一个 Java AI 应用 Agent。"
            + "你可以根据用户问题调用工具获取可靠信息，再用中文给出简洁、可落地的回答。"
            + "如果工具结果不足，要明确说明边界。不要编造业务数据。";

    private final ChatClient chatClient;
    private final AgentToolBox agentToolBox;
    private final String model;
    private final String apiKey;

    public AgentService(ChatClient.Builder chatClientBuilder,
                        AgentToolBox agentToolBox,
                        @Value("${spring.ai.openai.chat.options.model:deepseek-chat}") String model,
                        @Value("${spring.ai.openai.api-key:}") String apiKey) {
        this.chatClient = chatClientBuilder.build();
        this.agentToolBox = agentToolBox;
        this.model = model;
        this.apiKey = apiKey;
    }

    public AgentChatResponse chat(AgentChatRequest request) {
        if (request == null || !StringUtils.hasText(request.getMessage())) {
            throw new IllegalArgumentException("请输入 Agent 要处理的问题。");
        }

        if (!hasRealApiKey()) {
            return localAgent(request.getMessage());
        }

        String userMessage = buildUserMessage(request);
        String reply = chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(userMessage)
                .tools(agentToolBox)
                .call()
                .content();

        return new AgentChatResponse(model, "spring-ai-tool-calling", reply, true,
                Arrays.asList("Spring AI 自动选择工具，实际工具调用由模型决策"));
    }

    private AgentChatResponse localAgent(String message) {
        String text = message.toLowerCase(Locale.ROOT);
        List<String> usedTools = new ArrayList<String>();
        StringBuilder reply = new StringBuilder();

        if (containsAny(text, "题", "测评", "报告", "心理")) {
            usedTools.add("get_psychology_test_summary");
            reply.append(agentToolBox.getPsychologyTestSummary()).append("\n\n");
        }

        if (containsAny(text, "工单", "人工", "客服", "投诉", "报错", "打不开")) {
            usedTools.add("create_support_ticket");
            reply.append(agentToolBox.createSupportTicket(message)).append("\n\n");
        }

        if (containsAny(text, "agent", "知识库", "rag", "学习", "ai", "java")) {
            usedTools.add("explain_ai_learning_path");
            reply.append(agentToolBox.explainAiLearningPath("Java 后端转 AI 应用开发")).append("\n\n");
        }

        if (usedTools.isEmpty()) {
            usedTools.add("local_planner");
            reply.append("本地 Agent 已收到你的问题。当前可演示三类工具：心理测评信息查询、客服工单创建、Java AI 学习路线。")
                    .append("你可以问：帮我创建一个打不开报告的工单，或者 Java 后端怎么学习 Agent 和知识库。");
        }

        return new AgentChatResponse(model, "local-agent-demo", reply.toString().trim(), false, usedTools);
    }

    private String buildUserMessage(AgentChatRequest request) {
        if (!StringUtils.hasText(request.getScene())) {
            return request.getMessage().trim();
        }
        return "业务场景：" + request.getScene().trim() + "\n用户问题：" + request.getMessage().trim();
    }

    private boolean hasRealApiKey() {
        return StringUtils.hasText(apiKey) && !"demo-key-placeholder".equals(apiKey);
    }

    private boolean containsAny(String text, String... words) {
        for (String word : words) {
            if (text.contains(word.toLowerCase(Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }
}
