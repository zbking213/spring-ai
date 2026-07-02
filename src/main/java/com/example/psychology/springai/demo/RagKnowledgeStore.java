package com.example.psychology.springai.demo;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Component
public class RagKnowledgeStore {
    private final List<KnowledgeDocument> documents = Arrays.asList(
            new KnowledgeDocument("spring-ai-chatclient",
                    "ChatClient 是 Spring AI 调用聊天模型的核心入口，适合封装提示词、工具调用、Advisor 和响应处理。"),
            new KnowledgeDocument("spring-ai-rag",
                    "RAG 的链路是文档加载、切片、Embedding、向量存储、相似度检索、拼接上下文、调用模型生成答案。"),
            new KnowledgeDocument("spring-ai-tool-calling",
                    "Tool Calling 让模型在需要业务数据时调用 Java 方法，例如查订单、查库存、建工单、查用户资料。"),
            new KnowledgeDocument("spring-ai-agent",
                    "Agent 负责把复杂任务拆成多步，决定什么时候检索知识库，什么时候调用工具，什么时候追问用户。"),
            new KnowledgeDocument("spring-ai-production",
                    "生产环境需要记录 traceId、模型名、耗时、token、工具调用结果、异常信息，并对模型输出做校验。")
    );

    public List<KnowledgeDocument> search(String question, int limit) {
        String normalized = StringUtils.hasText(question) ? question.toLowerCase(Locale.ROOT) : "";
        List<KnowledgeDocument> sorted = new ArrayList<KnowledgeDocument>(documents);
        sorted.sort(Comparator.comparingInt(doc -> -score(normalized, doc)));
        return sorted.subList(0, Math.min(limit, sorted.size()));
    }

    private int score(String question, KnowledgeDocument document) {
        String content = document.getContent().toLowerCase(Locale.ROOT);
        int score = 0;
        for (String token : question.split("[\\s,，。？?]+")) {
            if (StringUtils.hasText(token) && content.contains(token)) {
                score += token.length();
            }
        }
        if (question.contains("rag") && content.contains("rag")) {
            score += 20;
        }
        if (question.contains("agent") && content.contains("agent")) {
            score += 20;
        }
        if (question.contains("tool") || question.contains("函数") || question.contains("工具")) {
            if (content.contains("tool") || content.contains("工具")) {
                score += 20;
            }
        }
        return score;
    }

    public static class KnowledgeDocument {
        private final String id;
        private final String content;

        public KnowledgeDocument(String id, String content) {
            this.id = id;
            this.content = content;
        }

        public String getId() {
            return id;
        }

        public String getContent() {
            return content;
        }
    }
}
