package com.example.psychology.springai.demo;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Arrays;

@Service
public class FunctionCallingDemoService {
    private final ChatClient chatClient;
    private final FunctionCallingDemoTools tools;
    private final String model;
    private final String apiKey;

    public FunctionCallingDemoService(ChatClient.Builder chatClientBuilder,
                                      FunctionCallingDemoTools tools,
                                      @Value("${spring.ai.openai.chat.options.model:deepseek-chat}") String model,
                                      @Value("${spring.ai.openai.api-key:}") String apiKey) {
        this.chatClient = chatClientBuilder.build();
        this.tools = tools;
        this.model = model;
        this.apiKey = apiKey;
    }

    public CodeDemoResponse callTool(String message) {
        String userMessage = StringUtils.hasText(message)
                ? message.trim()
                : "帮我查一下订单 10086 的状态，如果有问题就建一个工单。";

        String reply;
        if (hasRealApiKey()) {
            reply = chatClient.prompt()
                    .system("你是企业客服助手。需要业务数据时必须调用工具，不要编造订单、工单、会员信息。")
                    .user(userMessage)
                    .tools(tools)
                    .call()
                    .content();
        } else {
            String order = tools.queryOrderStatus("10086");
            String ticket = tools.createSupportTicket("用户想确认订单 10086 的物流状态");
            reply = "这里是本地 Function Calling 演示：\n" + order + "\n" + ticket;
        }

        CodeDemoResponse response = new CodeDemoResponse("Function Calling / Tool Calling", "tool-calling", model, reply, hasRealApiKey());
        response.getSteps().add("1. 用 @Tool 暴露 Java 方法");
        response.getSteps().add("2. 调用 ChatClient 时传入 .tools(tools)");
        response.getSteps().add("3. 模型判断是否需要调用工具");
        response.getSteps().add("4. Java 工具返回可信业务结果，模型再组织成自然语言");
        response.getDetails().put("toolClass", "FunctionCallingDemoTools");
        response.getDetails().put("availableTools", Arrays.asList("query_order_status", "create_support_ticket", "query_member_level"));
        return response;
    }

    private boolean hasRealApiKey() {
        return StringUtils.hasText(apiKey) && !"demo-key-placeholder".equals(apiKey);
    }
}
