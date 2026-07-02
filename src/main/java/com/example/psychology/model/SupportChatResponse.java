package com.example.psychology.model;

import java.util.List;

public class SupportChatResponse {
    private String reply;
    private String intent;
    private boolean aiGenerated;
    private boolean handoffSuggested;
    private String ticketId;
    private List<String> suggestions;

    public SupportChatResponse(String reply, String intent, boolean aiGenerated,
                               boolean handoffSuggested, String ticketId, List<String> suggestions) {
        this.reply = reply;
        this.intent = intent;
        this.aiGenerated = aiGenerated;
        this.handoffSuggested = handoffSuggested;
        this.ticketId = ticketId;
        this.suggestions = suggestions;
    }

    public String getReply() { return reply; }
    public String getIntent() { return intent; }
    public boolean isAiGenerated() { return aiGenerated; }
    public boolean isHandoffSuggested() { return handoffSuggested; }
    public String getTicketId() { return ticketId; }
    public List<String> getSuggestions() { return suggestions; }
}
