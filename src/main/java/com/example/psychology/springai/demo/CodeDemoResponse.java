package com.example.psychology.springai.demo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CodeDemoResponse {
    private String demo;
    private String mode;
    private String model;
    private String reply;
    private boolean aiGenerated;
    private List<String> steps = new ArrayList<String>();
    private Map<String, Object> details = new LinkedHashMap<String, Object>();

    public CodeDemoResponse() {
    }

    public CodeDemoResponse(String demo, String mode, String model, String reply, boolean aiGenerated) {
        this.demo = demo;
        this.mode = mode;
        this.model = model;
        this.reply = reply;
        this.aiGenerated = aiGenerated;
    }

    public String getDemo() {
        return demo;
    }

    public void setDemo(String demo) {
        this.demo = demo;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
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

    public boolean isAiGenerated() {
        return aiGenerated;
    }

    public void setAiGenerated(boolean aiGenerated) {
        this.aiGenerated = aiGenerated;
    }

    public List<String> getSteps() {
        return steps;
    }

    public void setSteps(List<String> steps) {
        this.steps = steps;
    }

    public Map<String, Object> getDetails() {
        return details;
    }

    public void setDetails(Map<String, Object> details) {
        this.details = details;
    }
}
