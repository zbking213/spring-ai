package com.example.psychology.model;

public class DeepSeekChatResponse {
    private String model;
    private String reply;

    public DeepSeekChatResponse() {
    }

    public DeepSeekChatResponse(String model, String reply) {
        this.model = model;
        this.reply = reply;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getReply() {
        return reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }
}
