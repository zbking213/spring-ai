package com.example.psychology.model;

public class AnalysisResponse {
    private String summary;
    private boolean aiGenerated;

    public AnalysisResponse() {
    }

    public AnalysisResponse(String summary, boolean aiGenerated) {
        this.summary = summary;
        this.aiGenerated = aiGenerated;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public boolean isAiGenerated() {
        return aiGenerated;
    }

    public void setAiGenerated(boolean aiGenerated) {
        this.aiGenerated = aiGenerated;
    }
}
