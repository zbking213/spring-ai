package com.example.psychology.model;

import java.util.ArrayList;
import java.util.List;

public class AgentChatResponse {
    private String model;
    private String mode;
    private String reply;
    private boolean aiGenerated;
    private List<String> usedTools = new ArrayList<String>();

    public AgentChatResponse() {
    }

    public AgentChatResponse(String model, String mode, String reply, boolean aiGenerated, List<String> usedTools) {
        this.model = model;
        this.mode = mode;
        this.reply = reply;
        this.aiGenerated = aiGenerated;
        this.usedTools = usedTools;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getReply() {
        return reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }

    public boolean isAiGenerated() {
        return aiGenerated;
    }

    public void setAiGenerated(boolean aiGenerated) {
        this.aiGenerated = aiGenerated;
    }

    public List<String> getUsedTools() {
        return usedTools;
    }

    public void setUsedTools(List<String> usedTools) {
        this.usedTools = usedTools;
    }
}
