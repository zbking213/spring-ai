package com.example.psychology.controller;

import com.example.psychology.model.EcosystemRequest;
import com.example.psychology.model.EcosystemResponse;
import com.example.psychology.service.SpringAiEcosystemService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/spring-ai/ecosystem")
public class SpringAiEcosystemController {
    private final SpringAiEcosystemService ecosystemService;

    public SpringAiEcosystemController(SpringAiEcosystemService ecosystemService) {
        this.ecosystemService = ecosystemService;
    }

    @GetMapping("/layers")
    public List<Map<String, String>> layers() {
        return ecosystemService.layers();
    }

    @PostMapping("/model-access")
    public EcosystemResponse modelAccess(@RequestBody(required = false) EcosystemRequest request) {
        return ecosystemService.modelAccess(safe(request));
    }

    @PostMapping("/chat-client")
    public EcosystemResponse chatClient(@RequestBody(required = false) EcosystemRequest request) {
        return ecosystemService.chatClient(safe(request));
    }

    @PostMapping("/structured-output")
    public EcosystemResponse structuredOutput(@RequestBody(required = false) EcosystemRequest request) {
        return ecosystemService.structuredOutput(safe(request));
    }

    @PostMapping("/rag")
    public EcosystemResponse rag(@RequestBody(required = false) EcosystemRequest request) {
        return ecosystemService.rag(safe(request));
    }

    @PostMapping("/tool-calling")
    public EcosystemResponse toolCalling(@RequestBody(required = false) EcosystemRequest request) {
        return ecosystemService.toolCalling(safe(request));
    }

    @PostMapping("/mcp-agent-observability")
    public EcosystemResponse mcpAgentObservability(@RequestBody(required = false) EcosystemRequest request) {
        return ecosystemService.mcpAgentObservability(safe(request));
    }

    private EcosystemRequest safe(EcosystemRequest request) {
        return request == null ? new EcosystemRequest() : request;
    }
}
