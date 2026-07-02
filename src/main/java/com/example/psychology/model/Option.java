package com.example.psychology.model;

public class Option {
    private String key;
    private String text;
    private int score;

    public Option() {
    }

    public Option(String key, String text, int score) {
        this.key = key;
        this.text = text;
        this.score = score;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }
}
