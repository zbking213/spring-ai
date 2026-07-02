package com.example.psychology.service;

import com.example.psychology.AiProperties;
import com.example.psychology.model.AnalysisResponse;
import com.example.psychology.model.AnswerRequest;
import com.example.psychology.model.Option;
import com.example.psychology.model.Question;
import com.example.psychology.model.SelectedAnswer;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AnalysisService {
    private final QuestionService questionService;
    private final AiProperties aiProperties;
    private final RestTemplate restTemplate = new RestTemplate();

    public AnalysisService(QuestionService questionService, AiProperties aiProperties) {
        this.questionService = questionService;
        this.aiProperties = aiProperties;
    }

    public AnalysisResponse analyze(AnswerRequest request) {
        validate(request);
        String prompt = buildPrompt(request);

        if (!StringUtils.hasText(aiProperties.getApiKey())) {
            return new AnalysisResponse(buildLocalAnalysis(request), false);
        }

        try {
            return new AnalysisResponse(callAi(prompt), true);
        } catch (RuntimeException ex) {
            return new AnalysisResponse(buildLocalAnalysis(request) + "\n\nAI 服务暂时不可用，已先给出本地分析。", false);
        }
    }

    private void validate(AnswerRequest request) {
        if (request == null || request.getAnswers() == null || request.getAnswers().size() != questionService.getQuestions().size()) {
            throw new IllegalArgumentException("请完成全部 10 道题后再提交。");
        }
        for (SelectedAnswer answer : request.getAnswers()) {
            if (questionService.findOption(answer.getQuestionId(), answer.getOptionKey()) == null) {
                throw new IllegalArgumentException("答案中包含无效选项。");
            }
        }
    }

    private String buildPrompt(AnswerRequest request) {
        StringBuilder builder = new StringBuilder();
        builder.append("你是一位温和、专业的心理测评分析助手。请根据用户的 10 道选择题答案，输出中文分析。\n");
        builder.append("要求：不要做医学诊断；不要夸大结论；包含性格倾向、优势、可能压力点、成长建议四部分；语气真诚自然。\n");
        builder.append("用户昵称：").append(StringUtils.hasText(request.getNickname()) ? request.getNickname() : "未填写").append("\n\n");
        for (SelectedAnswer answer : request.getAnswers()) {
            Question question = questionService.findQuestion(answer.getQuestionId());
            Option option = questionService.findOption(answer.getQuestionId(), answer.getOptionKey());
            builder.append(question.getId())
                    .append(". ")
                    .append(question.getTitle())
                    .append(" 选择：")
                    .append(option.getKey())
                    .append(" - ")
                    .append(option.getText())
                    .append("\n");
        }
        return builder.toString();
    }

    @SuppressWarnings("unchecked")
    private String callAi(String prompt) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(aiProperties.getApiKey());

        Map<String, Object> systemMessage = new HashMap<String, Object>();
        systemMessage.put("role", "system");
        systemMessage.put("content", "你擅长用温和、非诊断式的语言做心理测评结果解读。");

        Map<String, Object> userMessage = new HashMap<String, Object>();
        userMessage.put("role", "user");
        userMessage.put("content", prompt);

        Map<String, Object> body = new HashMap<String, Object>();
        body.put("model", aiProperties.getModel());
        body.put("messages", new Map[]{systemMessage, userMessage});
        body.put("temperature", 0.7);

        Map<String, Object> response = restTemplate.postForObject(
                aiProperties.getBaseUrl(),
                new HttpEntity<Map<String, Object>>(body, headers),
                Map.class
        );
        List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
        Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
        return String.valueOf(message.get("content"));
    }

    private String buildLocalAnalysis(AnswerRequest request) {
        int plan = 0;
        int explore = 0;
        int relate = 0;
        List<String> selectedTexts = new ArrayList<String>();

        for (SelectedAnswer answer : request.getAnswers()) {
            Option option = questionService.findOption(answer.getQuestionId(), answer.getOptionKey());
            selectedTexts.add(option.getText());
            if ("A".equalsIgnoreCase(option.getKey())) {
                plan++;
            } else if ("B".equalsIgnoreCase(option.getKey())) {
                explore++;
            } else {
                relate++;
            }
        }

        String type;
        String advice;
        if (plan >= explore && plan >= relate) {
            type = "稳定规划型";
            advice = "你习惯先把局面看清楚，再稳稳推进。优势是可靠、条理清楚，压力点可能是遇到变化时容易紧绷。建议给计划保留一点弹性，把不可控当成预案的一部分。";
        } else if (explore >= plan && explore >= relate) {
            type = "灵感探索型";
            advice = "你对新鲜事物敏感，行动力和创造力比较突出。优势是能快速打开局面，压力点可能是持续收尾时容易分心。建议把灵感落成小步骤，让热情更容易变成结果。";
        } else {
            type = "共情连接型";
            advice = "你很在意人与人之间的感受和氛围，擅长理解他人。优势是有亲和力、能协调关系，压力点可能是过度照顾别人而忽略自己。建议更清楚地表达边界，也给自己的需求留位置。";
        }

        return "你的测评倾向是：" + type + "\n\n"
                + advice + "\n\n"
                + "这份结果更适合作为自我观察的参考，不代表医学或临床诊断。";
    }
}
