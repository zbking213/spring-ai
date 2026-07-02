package com.example.psychology.service;

import com.example.psychology.AiProperties;
import com.example.psychology.model.ChatMessage;
import com.example.psychology.model.SupportChatRequest;
import com.example.psychology.model.SupportChatResponse;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class CustomerSupportService {
    private static final int MAX_MESSAGE_LENGTH = 1000;
    private static final int MAX_HISTORY = 8;

    private final AiProperties aiProperties;
    private final RestTemplate restTemplate = new RestTemplate();

    public CustomerSupportService(AiProperties aiProperties) {
        this.aiProperties = aiProperties;
    }

    public SupportChatResponse chat(SupportChatRequest request) {
        validate(request);
        String message = request.getMessage().trim();
        String intent = detectIntent(message);
        boolean handoff = "human_handoff".equals(intent) || "safety".equals(intent);
        String ticketId = "human_handoff".equals(intent) ? createTicketId() : null;
        String reply;
        boolean aiGenerated = false;

        if ("safety".equals(intent)) {
            reply = "听起来你现在可能正处在很难熬的时刻。这里的测评和客服不能代替紧急援助。请立即联系身边可信任的人，并拨打当地急救电话或心理危机干预热线；如果存在即时危险，请不要独处。";
        } else if ("human_handoff".equals(intent)) {
            reply = "已经为你登记人工处理，工单号是 " + ticketId + "。请继续告诉我问题现象、发生时间和你使用的设备，我会把信息一起整理给人工客服。";
        } else if (StringUtils.hasText(aiProperties.getApiKey())) {
            try {
                reply = callAi(request, intent);
                aiGenerated = true;
            } catch (RuntimeException ex) {
                reply = localReply(intent);
            }
        } else {
            reply = localReply(intent);
        }

        return new SupportChatResponse(reply, intent, aiGenerated, handoff, ticketId, suggestions(intent));
    }

    private void validate(SupportChatRequest request) {
        if (request == null || !StringUtils.hasText(request.getMessage())) {
            throw new IllegalArgumentException("请输入你想咨询的问题。");
        }
        if (request.getMessage().length() > MAX_MESSAGE_LENGTH) {
            throw new IllegalArgumentException("单条消息不能超过 1000 个字符。");
        }
    }

    private String detectIntent(String message) {
        String text = message.toLowerCase(Locale.ROOT);
        if (containsAny(text, "自杀", "不想活", "结束生命", "伤害自己", "轻生")) return "safety";
        if (containsAny(text, "人工", "真人", "投诉", "转接", "客服人员")) return "human_handoff";
        if (containsAny(text, "隐私", "数据", "保存", "泄露", "删除记录")) return "privacy";
        if (containsAny(text, "结果", "报告", "分析", "准确", "诊断")) return "report";
        if (containsAny(text, "提交", "加载", "打不开", "报错", "失败", "卡住")) return "technical";
        if (containsAny(text, "怎么测", "多少题", "多久", "流程", "开始测试")) return "test_guide";
        if (containsAny(text, "你好", "在吗", "hello", "hi")) return "greeting";
        return "general";
    }

    private boolean containsAny(String text, String... words) {
        for (String word : words) if (text.contains(word)) return true;
        return false;
    }

    private String localReply(String intent) {
        if ("greeting".equals(intent)) return "你好，我是心语测评客服。你可以问我测试流程、报告解读、隐私或页面故障，也可以直接要求转人工。";
        if ("test_guide".equals(intent)) return "测评一共 10 道选择题，每题选择最接近你近期状态的一项。全部完成后点击“生成分析”，通常很快就能看到报告。没有标准答案，按第一感受选择即可。";
        if ("report".equals(intent)) return "报告描述的是你当前回答呈现出的倾向，用来帮助自我观察，不是医学或临床诊断。状态会随经历和时间变化。如果你告诉我报告中不理解的部分，我可以继续解释。";
        if ("privacy".equals(intent)) return "当前演示版不会创建用户账号，也不会把测评记录保存到数据库。配置 AI 服务后，提交内容会发送到所配置的模型接口用于生成回复，正式上线前应补充隐私协议和数据删除机制。";
        if ("technical".equals(intent)) return "先确认 10 道题都已选择，再刷新页面重试。如果仍然失败，请告诉我浏览器、设备、出错步骤和页面提示；你也可以输入“转人工”，我会生成工单号。";
        return "我已经收到你的问题。目前我最擅长处理测试流程、报告说明、隐私和页面故障。你可以补充具体情况，或输入“转人工”交给人工客服。";
    }

    @SuppressWarnings("unchecked")
    private String callAi(SupportChatRequest request, String intent) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(aiProperties.getApiKey());

        List<Map<String, String>> messages = new ArrayList<Map<String, String>>();
        messages.add(message("system", "你是心语心理测评产品的中文客服。只回答产品使用、报告说明、隐私和故障排查。"
                + "已知：产品有10道题；报告仅供自我观察，不是医学诊断；未配置数据库时不持久化记录。"
                + "回复简洁、温和、可执行，不虚构订单或政策。资料不足时主动说明，并建议转人工。当前意图：" + intent));

        List<ChatMessage> history = request.getHistory() == null ? new ArrayList<ChatMessage>() : request.getHistory();
        int start = Math.max(0, history.size() - MAX_HISTORY);
        for (int i = start; i < history.size(); i++) {
            ChatMessage item = history.get(i);
            if (item != null && StringUtils.hasText(item.getContent())
                    && ("user".equals(item.getRole()) || "assistant".equals(item.getRole()))) {
                messages.add(message(item.getRole(), limit(item.getContent(), MAX_MESSAGE_LENGTH)));
            }
        }
        messages.add(message("user", request.getMessage().trim()));

        Map<String, Object> body = new HashMap<String, Object>();
        body.put("model", aiProperties.getModel());
        body.put("messages", messages);
        body.put("temperature", 0.3);

        Map<String, Object> response = restTemplate.postForObject(aiProperties.getBaseUrl(),
                new HttpEntity<Map<String, Object>>(body, headers), Map.class);
        List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
        Map<String, Object> responseMessage = (Map<String, Object>) choices.get(0).get("message");
        return String.valueOf(responseMessage.get("content"));
    }

    private Map<String, String> message(String role, String content) {
        Map<String, String> value = new HashMap<String, String>();
        value.put("role", role);
        value.put("content", content);
        return value;
    }

    private String limit(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max);
    }

    private String createTicketId() {
        return "CS-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMddHHmmss"));
    }

    private List<String> suggestions(String intent) {
        if ("technical".equals(intent)) return Arrays.asList("10 道题都选了", "报告一直加载", "转人工");
        if ("report".equals(intent)) return Arrays.asList("报告准确吗", "可以重新测试吗", "结果会保存吗");
        if ("privacy".equals(intent)) return Arrays.asList("会保存多久", "如何删除记录", "转人工");
        return Arrays.asList("怎么开始测试", "如何看懂报告", "隐私安全吗");
    }
}
