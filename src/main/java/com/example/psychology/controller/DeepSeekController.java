package com.example.psychology.controller;

import com.example.psychology.model.DeepSeekChatRequest;
import com.example.psychology.model.DeepSeekChatResponse;
import com.example.psychology.service.DeepSeekChatService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai/deepseek")
public class DeepSeekController {
    private final DeepSeekChatService deepSeekChatService;

    public DeepSeekController(DeepSeekChatService deepSeekChatService) {
        this.deepSeekChatService = deepSeekChatService;
    }

    @PostMapping("/chat")
    public DeepSeekChatResponse chat(@RequestBody DeepSeekChatRequest request) {
        return deepSeekChatService.chat(request);
    }
}
