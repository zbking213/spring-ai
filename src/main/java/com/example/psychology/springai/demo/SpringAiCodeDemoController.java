package com.example.psychology.springai.demo;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/spring-ai/code-demo")
public class SpringAiCodeDemoController {
    private final LlmChatDemoService llmChatDemoService;
    private final RagDemoService ragDemoService;
    private final FunctionCallingDemoService functionCallingDemoService;
    private final AgentDemoService agentDemoService;

    public SpringAiCodeDemoController(LlmChatDemoService llmChatDemoService,
                                      RagDemoService ragDemoService,
                                      FunctionCallingDemoService functionCallingDemoService,
                                      AgentDemoService agentDemoService) {
        this.llmChatDemoService = llmChatDemoService;
        this.ragDemoService = ragDemoService;
        this.functionCallingDemoService = functionCallingDemoService;
        this.agentDemoService = agentDemoService;
    }

    @PostMapping("/llm-chat")
    public CodeDemoResponse llmChat(@RequestBody(required = false) CodeDemoRequest request) {
        return llmChatDemoService.chat(messageOf(request));
    }

    @PostMapping("/rag")
    public CodeDemoResponse rag(@RequestBody(required = false) CodeDemoRequest request) {
        return ragDemoService.ask(messageOf(request));
    }

    @PostMapping("/function-calling")
    public CodeDemoResponse functionCalling(@RequestBody(required = false) CodeDemoRequest request) {
        return functionCallingDemoService.callTool(messageOf(request));
    }

    @PostMapping("/agent")
    public CodeDemoResponse agent(@RequestBody(required = false) CodeDemoRequest request) {
        return agentDemoService.run(messageOf(request));
    }

    private String messageOf(CodeDemoRequest request) {
        return request == null ? null : request.getMessage();
    }
}
