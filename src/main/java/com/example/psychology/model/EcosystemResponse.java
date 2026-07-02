package com.example.psychology.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EcosystemResponse {
    private String layer;
    private String title;
    private String model;
    private String mode;
    private String reply;
    private boolean aiGenerated;
    private List<String> steps = new ArrayList<String>();
    private Map<String, Object> details = new LinkedHashMap<String, Object>();

    public EcosystemResponse() {
    }

    public EcosystemResponse(String layer, String title, String model, String mode, String reply, boolean aiGenerated) {
        this.layer = layer;
        this.title = title;
        this.model = model;
        this.mode = mode;
        this.reply = reply;
        this.aiGenerated = aiGenerated;
    }

    public String getLayer() {
        return layer;
    }

    public void setLayer(String layer) {
        this.layer = layer;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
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
