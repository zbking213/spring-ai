package com.example.psychology.springai.demo;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class LlmChatDemoService {
    private final ChatClient chatClient;
    private final String model;
    private final String apiKey;

    public LlmChatDemoService(ChatClient.Builder chatClientBuilder,
                              @Value("${spring.ai.openai.chat.options.model:deepseek-chat}") String model,
                              @Value("${spring.ai.openai.api-key:}") String apiKey) {
        this.chatClient = chatClientBuilder.build();
        this.model = model;
        this.apiKey = apiKey;
    }

    public CodeDemoResponse chat(String message) {
        String userMessage = StringUtils.hasText(message) ? message.trim() : "用 3 句话解释 Spring AI。";

        String reply;
        if (hasRealApiKey()) {
            reply = chatClient.prompt()
                    .system("你是一个面向 Java 后端工程师的中文 AI 助手，回答要短、清晰、可落地。")
                    .user(userMessage)
                    .call()
                    .content();
        } else {
            reply = "这里是本地兜底回复：真实项目中，ChatClient 会读取 spring.ai.openai 配置，"
                    + "把 system prompt 和 user prompt 发给大模型，然后返回 content。";
        }

        CodeDemoResponse response = new CodeDemoResponse("调用大模型", "chat-client", model, reply, hasRealApiKey());
        response.getSteps().add("1. 注入 ChatClient.Builder");
        response.getSteps().add("2. 设置 system prompt 和 user prompt");
        response.getSteps().add("3. 调用 chatClient.prompt().call().content()");
        response.getDetails().put("coreCode", "chatClient.prompt().system(...).user(...).call().content()");
        response.getDetails().put("apiKeyConfigured", hasRealApiKey());
        return response;
    }

    private boolean hasRealApiKey() {
        return StringUtils.hasText(apiKey) && !"demo-key-placeholder".equals(apiKey);
    }
}
