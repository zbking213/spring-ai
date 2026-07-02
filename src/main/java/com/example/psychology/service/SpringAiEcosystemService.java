package com.example.psychology.service;

import com.example.psychology.model.EcosystemRequest;
import com.example.psychology.model.EcosystemResponse;
import com.example.psychology.model.ProfileInsight;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class SpringAiEcosystemService {
    private static final List<KnowledgeDoc> KNOWLEDGE_BASE = Arrays.asList(
            new KnowledgeDoc("model-access", "模型接入层",
                    "Spring AI 用 starter 和统一接口接入 OpenAI、DeepSeek、Ollama、Azure OpenAI 等模型。"
                            + "应用代码尽量依赖 ChatClient、EmbeddingModel 这类抽象，而不是直接依赖某个厂商 SDK。"),
            new KnowledgeDoc("chat-client", "ChatClient 应用层",
                    "ChatClient 是 Spring AI 里最常用的聊天入口。它负责 system prompt、user prompt、"
                            + "流式输出、工具调用、Advisor 以及模型响应的统一调用风格。"),
            new KnowledgeDoc("structured-output", "Prompt 与结构化输出",
                    "企业 Java 应用通常需要稳定 DTO，而不是一段散文。结构化输出会把模型结果约束成 JSON、"
                            + "Java Bean 或业务字段，再做校验和兜底。"),
            new KnowledgeDoc("rag", "RAG 知识库层",
                    "RAG 的基本链路是文档加载、切片、Embedding、向量入库、相似度检索、拼接上下文、再交给模型回答。"
                            + "Spring AI 支持 PGVector、Redis、Milvus、Elasticsearch、Qdrant 等向量库。"),
            new KnowledgeDoc("tool-calling", "Tool Calling",
                    "Tool Calling 让模型在需要业务数据时调用 Java 方法，比如查订单、建工单、查库存。"
                            + "模型负责判断何时调用，Java 服务负责返回可信结果。"),
            new KnowledgeDoc("mcp-agent-observability", "MCP、Agent 与可观测性",
                    "MCP 负责把外部工具标准化接入模型上下文。Agent 负责多步任务规划和工具编排。"
                            + "可观测性要记录请求编号、模型、token、耗时、工具调用和失败原因。")
    );

    private final ChatClient chatClient;
    private final AgentToolBox agentToolBox;
    private final String model;
    private final String apiKey;

    public SpringAiEcosystemService(ChatClient.Builder chatClientBuilder,
                                    AgentToolBox agentToolBox,
                                    @Value("${spring.ai.openai.chat.options.model:deepseek-chat}") String model,
                                    @Value("${spring.ai.openai.api-key:}") String apiKey) {
        this.chatClient = chatClientBuilder.build();
        this.agentToolBox = agentToolBox;
        this.model = model;
        this.apiKey = apiKey;
    }

    public EcosystemResponse modelAccess(EcosystemRequest request) {
        String message = valueOrDefault(request.getMessage(), "用一句话解释 Spring AI 的模型接入层。");
        String reply = callOrFallback("你是 Spring AI 架构讲师，用中文短答。", message,
                "模型接入层已经落地为当前项目的 spring-ai-starter-model-openai 配置。"
                        + "通过 base-url 指向 DeepSeek，通过 model 选择 deepseek-chat，业务代码只使用 ChatClient。");
        EcosystemResponse response = base("01", "模型接入层", "model-access", reply);
        response.getSteps().add("读取 spring.ai.openai.* 配置");
        response.getSteps().add("由 Spring Boot 自动创建模型客户端");
        response.getSteps().add("业务代码通过 ChatClient 调用模型");
        response.getDetails().put("providerCompatibleWith", "OpenAI-compatible API");
        response.getDetails().put("configuredModel", model);
        response.getDetails().put("hasApiKey", hasRealApiKey());
        return response;
    }

    public EcosystemResponse chatClient(EcosystemRequest request) {
        String scene = valueOrDefault(request.getScene(), "Java 后端学习 Spring AI");
        String message = valueOrDefault(request.getMessage(), "我该怎么开始 Spring AI？");
        String reply = callOrFallback(
                "你是一个面向 Java 后端的中文 AI 助手。回答要清晰、务实、可落地。",
                "场景：" + scene + "\n用户：" + message,
                "ChatClient 层已经落地：Controller 接收请求，Service 组装 system/user prompt，"
                        + "ChatClient.call().content() 返回文本。生产中可继续加流式输出、Advisor 和会话记忆。");
        EcosystemResponse response = base("02", "ChatClient 应用层", "chat-client", reply);
        response.getSteps().add("Controller 接收用户消息");
        response.getSteps().add("Service 设置 system prompt 和 user prompt");
        response.getSteps().add("ChatClient 统一发起模型调用");
        return response;
    }

    public EcosystemResponse structuredOutput(EcosystemRequest request) {
        String text = valueOrDefault(request.getText(),
                "Java 后端，3 年经验，熟悉 Spring Boot、MySQL、Redis，正在学习 Spring AI 和 RAG。");
        ProfileInsight insight = localProfileInsight(text);

        EcosystemResponse response = base("03", "Prompt 与结构化输出", "structured-output",
                "已经把输入文本落成 Java DTO：岗位=" + insight.getRole()
                        + "，阶段=" + insight.getSeniority()
                        + "，匹配度=" + insight.getMatchScore() + "。");
        response.getSteps().add("先定义 Java DTO：ProfileInsight");
        response.getSteps().add("Prompt 要求模型返回稳定字段");
        response.getSteps().add("后端校验字段并提供本地兜底");
        response.getDetails().put("input", text);
        response.getDetails().put("dto", insight);
        return response;
    }

    public EcosystemResponse rag(EcosystemRequest request) {
        String question = valueOrDefault(request.getMessage(), "Spring AI 的 RAG 怎么落地？");
        List<KnowledgeDoc> hits = retrieve(question);
        String context = buildContext(hits);
        String fallback = "RAG 已经落地为一个轻量知识库演示：先从内置 Spring AI 文档片段检索相关内容，"
                + "再把检索结果作为上下文组织回答。真实项目里，把这里的内存检索替换成 PGVector、Redis、Milvus 或 Qdrant 即可。\n\n"
                + "命中的资料：\n" + context;
        String reply = callOrFallback(
                "你是 Spring AI RAG 助手。只能基于给定上下文回答，不确定就说明边界。",
                "上下文：\n" + context + "\n\n问题：" + question,
                fallback);

        EcosystemResponse response = base("04", "RAG 知识库层", "rag", reply);
        response.getSteps().add("文档加载：内置 6 条 Spring AI 生态知识片段");
        response.getSteps().add("检索：按问题关键词做轻量相似度匹配");
        response.getSteps().add("生成：把命中文档作为上下文交给模型或本地兜底");
        response.getDetails().put("question", question);
        response.getDetails().put("sources", hits);
        return response;
    }

    public EcosystemResponse toolCalling(EcosystemRequest request) {
        String message = valueOrDefault(request.getMessage(), "帮我看看心理测评有多少题，并说明 Java 后端怎么学 RAG。");
        if (hasRealApiKey()) {
            String reply = chatClient.prompt()
                    .system("你是 Spring AI Tool Calling 演示助手。需要业务数据时调用可用工具。")
                    .user(message)
                    .tools(agentToolBox)
                    .call()
                    .content();
            EcosystemResponse response = base("05", "Tool Calling", "spring-ai-tool-calling", reply);
            response.setAiGenerated(true);
            response.getSteps().add("把 AgentToolBox 注册给 ChatClient");
            response.getSteps().add("模型判断是否调用工具");
            response.getSteps().add("Java 方法返回可信业务结果");
            response.getDetails().put("toolBean", "AgentToolBox");
            return response;
        }

        List<String> toolResults = new ArrayList<String>();
        toolResults.add(agentToolBox.getPsychologyTestSummary());
        toolResults.add(agentToolBox.explainAiLearningPath("Java 后端学习 Spring AI RAG"));
        EcosystemResponse response = base("05", "Tool Calling", "local-tool-calling",
                "本地演示模式已主动调用 Java 工具：\n" + String.join("\n", toolResults));
        response.getSteps().add("识别用户意图");
        response.getSteps().add("调用 AgentToolBox Java 方法");
        response.getSteps().add("把工具结果整理成自然语言");
        response.getDetails().put("calledTools", Arrays.asList("get_psychology_test_summary", "explain_ai_learning_path"));
        return response;
    }

    public EcosystemResponse mcpAgentObservability(EcosystemRequest request) {
        Instant start = Instant.now();
        String traceId = UUID.randomUUID().toString();
        String message = valueOrDefault(request.getMessage(), "设计一个企业知识库问答 Agent。");
        List<String> plan = Arrays.asList(
                "接收任务并生成 traceId",
                "选择工具注册表：knowledge_search、business_tool、handoff",
                "执行 RAG 或 Tool Calling",
                "记录模型、耗时、模式和工具结果",
                "返回可审计的 Agent 回复"
        );
        String reply = callOrFallback(
                "你是 Spring AI Agent 架构师。请输出一个短小的落地方案。",
                message,
                "MCP/Agent/可观测性层已经落地为一次可追踪的编排演示。真实系统中，MCP Server 负责暴露外部工具，"
                        + "Agent 负责多步规划，Micrometer/日志系统负责记录 traceId、耗时、模型、工具调用和错误。");
        long elapsedMs = Duration.between(start, Instant.now()).toMillis();

        EcosystemResponse response = base("06", "MCP、Agent 与可观测性", "agent-observability", reply);
        response.getSteps().addAll(plan);
        response.getDetails().put("traceId", traceId);
        response.getDetails().put("elapsedMs", elapsedMs);
        response.getDetails().put("mcpReadyTools", Arrays.asList("knowledge_search", "support_ticket", "learning_path"));
        response.getDetails().put("observabilityFields", Arrays.asList("traceId", "model", "mode", "elapsedMs", "toolCalls"));
        return response;
    }

    public List<Map<String, String>> layers() {
        List<Map<String, String>> layers = new ArrayList<Map<String, String>>();
        layers.add(layer("01", "模型接入层", "/api/spring-ai/ecosystem/model-access"));
        layers.add(layer("02", "ChatClient 应用层", "/api/spring-ai/ecosystem/chat-client"));
        layers.add(layer("03", "Prompt 与结构化输出", "/api/spring-ai/ecosystem/structured-output"));
        layers.add(layer("04", "RAG 知识库层", "/api/spring-ai/ecosystem/rag"));
        layers.add(layer("05", "Tool Calling", "/api/spring-ai/ecosystem/tool-calling"));
        layers.add(layer("06", "MCP、Agent 与可观测性", "/api/spring-ai/ecosystem/mcp-agent-observability"));
        return layers;
    }

    private EcosystemResponse base(String layer, String title, String mode, String reply) {
        return new EcosystemResponse(layer, title, model, mode, reply, hasRealApiKey());
    }

    private String callOrFallback(String systemPrompt, String userPrompt, String fallback) {
        if (!hasRealApiKey()) {
            return fallback;
        }
        return chatClient.prompt()
                .system(systemPrompt)
                .user(userPrompt)
                .call()
                .content();
    }

    private ProfileInsight localProfileInsight(String text) {
        String normalized = text.toLowerCase(Locale.ROOT);
        ProfileInsight insight = new ProfileInsight();
        insight.setRole(normalized.contains("ai") || normalized.contains("rag")
                ? "Java AI 应用工程师"
                : "Java 后端工程师");
        insight.setSeniority(normalized.contains("5 年") || normalized.contains("高级") ? "高级" : "中级成长阶段");
        insight.setMatchScore(normalized.contains("spring") ? 82 : 68);
        insight.setStrengths(Arrays.asList("Java/Spring 基础可复用", "适合从业务系统接入 AI", "可以先做 ChatClient 和 Tool Calling"));
        insight.setRisks(Arrays.asList("RAG 评测与数据治理容易被低估", "模型输出需要校验，不能直接写入核心业务"));
        insight.setNextSteps(Arrays.asList("跑通 ChatClient", "做一个结构化 DTO 输出", "用 PGVector 或 Redis 替换内存 RAG"));
        return insight;
    }

    private List<KnowledgeDoc> retrieve(String question) {
        String normalized = question.toLowerCase(Locale.ROOT);
        List<KnowledgeDoc> docs = new ArrayList<KnowledgeDoc>(KNOWLEDGE_BASE);
        docs.sort(Comparator.comparingInt(doc -> -score(normalized, doc)));
        return docs.subList(0, Math.min(3, docs.size()));
    }

    private int score(String question, KnowledgeDoc doc) {
        int score = 0;
        String haystack = (doc.title + " " + doc.content).toLowerCase(Locale.ROOT);
        for (String token : question.split("[\\s,，。？?]+")) {
            if (StringUtils.hasText(token) && haystack.contains(token)) {
                score += token.length();
            }
        }
        if (question.contains("rag") && haystack.contains("rag")) {
            score += 20;
        }
        if (question.contains("agent") && haystack.contains("agent")) {
            score += 20;
        }
        if (question.contains("工具") && haystack.contains("tool")) {
            score += 12;
        }
        return score;
    }

    private String buildContext(List<KnowledgeDoc> hits) {
        StringBuilder builder = new StringBuilder();
        for (KnowledgeDoc hit : hits) {
            builder.append("- [").append(hit.id).append("] ")
                    .append(hit.title).append("：").append(hit.content).append("\n");
        }
        return builder.toString();
    }

    private Map<String, String> layer(String id, String name, String endpoint) {
        Map<String, String> item = new LinkedHashMap<String, String>();
        item.put("id", id);
        item.put("name", name);
        item.put("endpoint", endpoint);
        return item;
    }

    private boolean hasRealApiKey() {
        return StringUtils.hasText(apiKey) && !"demo-key-placeholder".equals(apiKey);
    }

    private String valueOrDefault(String value, String defaultValue) {
        return StringUtils.hasText(value) ? value.trim() : defaultValue;
    }

    public static class KnowledgeDoc {
        private String id;
        private String title;
        private String content;

        public KnowledgeDoc(String id, String title, String content) {
            this.id = id;
            this.title = title;
            this.content = content;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }
    }
}
