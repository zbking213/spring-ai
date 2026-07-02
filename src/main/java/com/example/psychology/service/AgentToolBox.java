package com.example.psychology.service;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class AgentToolBox {
    private final QuestionService questionService;

    public AgentToolBox(QuestionService questionService) {
        this.questionService = questionService;
    }

    @Tool(name = "get_psychology_test_summary", description = "查询心理测评产品的题目数量、报告规则和使用边界。")
    public String getPsychologyTestSummary() {
        return "心理测评共有 " + questionService.getQuestions().size()
                + " 道选择题。报告用于自我观察，不是医学或临床诊断。"
                + "用户完成全部题目后可以生成分析报告。";
    }

    @Tool(name = "create_support_ticket", description = "当用户要求人工客服、投诉、故障处理时，创建一个演示工单号。")
    public String createSupportTicket(
            @ToolParam(description = "用户遇到的问题摘要") String issueSummary) {
        String ticketId = "AGENT-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMddHHmmss"));
        return "已创建演示工单 " + ticketId + "。问题摘要：" + issueSummary
                + "。请继续收集用户设备、浏览器、发生时间和复现步骤。";
    }

    @Tool(name = "explain_ai_learning_path", description = "给 Java 后端程序员生成 AI Agent、知识库、RAG 的学习路线。")
    public String explainAiLearningPath(
            @ToolParam(description = "学习目标或当前基础") String goal) {
        return "面向 " + goal + " 的路线：1. Spring AI 调用 DeepSeek；"
                + "2. 学会 Tool Calling，让模型调用 Java 方法；"
                + "3. 做 RAG 知识库，掌握文档切分、Embedding、向量检索；"
                + "4. 做 Agent 编排，把意图识别、工具调用、结果校验串起来；"
                + "5. 再补本体/知识图谱，用实体、关系、规则描述复杂业务。";
    }
}
