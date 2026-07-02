package com.example.psychology.springai.demo;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RagDemoService {
    private final ChatClient chatClient;
    private final RagKnowledgeStore knowledgeStore;
    private final String model;
    private final String apiKey;

    public RagDemoService(ChatClient.Builder chatClientBuilder,
                          RagKnowledgeStore knowledgeStore,
                          @Value("${spring.ai.openai.chat.options.model:deepseek-chat}") String model,
                          @Value("${spring.ai.openai.api-key:}") String apiKey) {
        this.chatClient = chatClientBuilder.build();
        this.knowledgeStore = knowledgeStore;
        this.model = model;
        this.apiKey = apiKey;
    }

    public CodeDemoResponse ask(String question) {
        String userQuestion = StringUtils.hasText(question) ? question.trim() : "Spring AI 的 RAG 怎么写？";
        List<RagKnowledgeStore.KnowledgeDocument> hits = knowledgeStore.search(userQuestion, 3);
        String context = hits.stream()
                .map(doc -> "[" + doc.getId() + "] " + doc.getContent())
                .collect(Collectors.joining("\n"));

        String reply;
        if (hasRealApiKey()) {
            reply = chatClient.prompt()
                    .system("你是 RAG 问答助手。只能根据上下文回答，不确定就说明不知道。")
                    .user("上下文：\n" + context + "\n\n问题：" + userQuestion)
                    .call()
                    .content();
        } else {
            reply = "这里是本地 RAG 演示：先检索到相关知识片段，再把片段拼成上下文，最后交给模型回答。\n\n"
                    + "命中的上下文：\n" + context;
        }

        CodeDemoResponse response = new CodeDemoResponse("RAG 知识库问答", "rag", model, reply, hasRealApiKey());
        response.getSteps().add("1. 用户提出问题");
        response.getSteps().add("2. 从知识库检索 TopK 文档");
        response.getSteps().add("3. 把文档拼进 prompt 的上下文");
        response.getSteps().add("4. 调用大模型基于上下文回答");
        response.getDetails().put("question", userQuestion);
        response.getDetails().put("retrievedDocuments", hits);
        response.getDetails().put("nextStep", "真实项目可把 RagKnowledgeStore 替换成 PGVector、Milvus、Redis、Qdrant 等向量库。");
        return response;
    }

    private boolean hasRealApiKey() {
        return StringUtils.hasText(apiKey) && !"demo-key-placeholder".equals(apiKey);
    }
}
