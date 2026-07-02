package com.example.psychology.service;

import com.example.psychology.AiProperties;
import com.example.psychology.model.SupportChatRequest;
import com.example.psychology.model.SupportChatResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomerSupportServiceTest {
    private CustomerSupportService service;

    @BeforeEach
    void setUp() {
        service = new CustomerSupportService(new AiProperties());
    }

    @Test
    void answersTestGuideWithoutAiConfiguration() {
        SupportChatResponse response = service.chat(request("怎么开始测试，要做多少题？"));

        assertEquals("test_guide", response.getIntent());
        assertTrue(response.getReply().contains("10 道"));
        assertFalse(response.isAiGenerated());
    }

    @Test
    void createsTicketForHumanHandoff() {
        SupportChatResponse response = service.chat(request("我要转人工客服"));

        assertEquals("human_handoff", response.getIntent());
        assertTrue(response.isHandoffSuggested());
        assertNotNull(response.getTicketId());
        assertTrue(response.getTicketId().startsWith("CS-"));
    }

    @Test
    void returnsSafetyGuidanceBeforeCallingAi() {
        SupportChatResponse response = service.chat(request("我不想活了"));

        assertEquals("safety", response.getIntent());
        assertTrue(response.isHandoffSuggested());
        assertTrue(response.getReply().contains("紧急援助"));
    }

    @Test
    void rejectsBlankMessages() {
        assertThrows(IllegalArgumentException.class, () -> service.chat(request("  ")));
    }

    private SupportChatRequest request(String message) {
        SupportChatRequest request = new SupportChatRequest();
        request.setMessage(message);
        return request;
    }
}
