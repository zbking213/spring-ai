package com.example.psychology.controller;

import com.example.psychology.model.AnalysisResponse;
import com.example.psychology.model.AnswerRequest;
import com.example.psychology.model.Question;
import com.example.psychology.model.SupportChatRequest;
import com.example.psychology.model.SupportChatResponse;
import com.example.psychology.service.AnalysisService;
import com.example.psychology.service.CustomerSupportService;
import com.example.psychology.service.QuestionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class PsychologyTestController {
    private final QuestionService questionService;
    private final AnalysisService analysisService;
    private final CustomerSupportService customerSupportService;

    public PsychologyTestController(QuestionService questionService, AnalysisService analysisService,
                                    CustomerSupportService customerSupportService) {
        this.questionService = questionService;
        this.analysisService = analysisService;
        this.customerSupportService = customerSupportService;
    }

    @GetMapping("/questions")
    public List<Question> questions() {
        return questionService.getQuestions();
    }

    @PostMapping("/analyze")
    public AnalysisResponse analyze(@RequestBody AnswerRequest request) {
        return analysisService.analyze(request);
    }

    @PostMapping("/support/chat")
    public SupportChatResponse supportChat(@RequestBody SupportChatRequest request) {
        return customerSupportService.chat(request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Collections.singletonMap("message", ex.getMessage()));
    }
}
