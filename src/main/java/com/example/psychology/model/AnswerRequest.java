package com.example.psychology.model;

import java.util.ArrayList;
import java.util.List;

public class AnswerRequest {
    private String nickname;
    private List<SelectedAnswer> answers = new ArrayList<SelectedAnswer>();

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public List<SelectedAnswer> getAnswers() {
        return answers;
    }

    public void setAnswers(List<SelectedAnswer> answers) {
        this.answers = answers;
    }
}
