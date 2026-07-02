package com.example.psychology.service;

import com.example.psychology.model.DeepSeekChatRequest;
import com.example.psychology.model.DeepSeekChatResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class DeepSeekChatService {
    private static final String DEFAULT_SYSTEM_PROMPT = "你是一个面向 Java 后端程序员的中文 AI 助手，回答要清晰、务实、可落地。";

    private final ChatClient chatClient;
    private final String model;
    private final String apiKey;

    public DeepSeekChatService(ChatClient.Builder chatClientBuilder,
                               @Value("${spring.ai.openai.chat.options.model:deepseek-chat}") String model,
                               @Value("${spring.ai.openai.api-key:}") String apiKey) {
        this.chatClient = chatClientBuilder.build();
        this.model = model;
        this.apiKey = apiKey;
    }

    public DeepSeekChatResponse chat(DeepSeekChatRequest request) {
        if (request == null || !StringUtils.hasText(request.getMessage())) {
            throw new IllegalArgumentException("请输入要发送给 DeepSeek 的问题。");
        }
        if (!StringUtils.hasText(apiKey) || "demo-key-placeholder".equals(apiKey)) {
            return new DeepSeekChatResponse(model, "DeepSeek API Key 还没有配置。请先设置环境变量 DEEPSEEK_API_KEY，然后重启项目。");
        }

        String systemPrompt = StringUtils.hasText(request.getSystemPrompt())
                ? request.getSystemPrompt().trim()
                : DEFAULT_SYSTEM_PROMPT;

        String reply = chatClient.prompt()
                .system(systemPrompt)
                .user(request.getMessage().trim())
                .call()
                .content();

        return new DeepSeekChatResponse(model, reply);
    }
}
