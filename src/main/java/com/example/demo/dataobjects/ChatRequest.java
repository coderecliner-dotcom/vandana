package com.example.demo.dataobjects;

public class ChatRequest {

    private String userId;     // optional if you support multi-user
    private String answer;     // user's current answer
    private int questionId;    // which question they are answering



    public ChatRequest(String userId, String answer, int questionId) {
        this.userId = userId;
        this.answer = answer;
        this.questionId = questionId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public int getQuestionId() {
        return questionId;
    }

    public void setQuestionId(int questionId) {
        this.questionId = questionId;
    }
}

