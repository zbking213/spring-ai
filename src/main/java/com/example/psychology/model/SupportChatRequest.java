package com.example.psychology.model;

import java.util.ArrayList;
import java.util.List;

public class SupportChatRequest {
    private String message;
    private List<ChatMessage> history = new ArrayList<ChatMessage>();

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<ChatMessage> getHistory() {
        return history;
    }

    public void setHistory(List<ChatMessage> history) {
        this.history = history;
    }
}
