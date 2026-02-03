package com.example.demo.dataobjects;

import java.util.List;

public class ChatResponse {
    public int questionId;
    public String question;
    public String type;
    public List<String> options;
    public boolean completed;
    public Integer next;  // ADD THIS

    public String getEligibilityMessage() {
        return eligibilityMessage;
    }

    public void setEligibilityMessage(String eligibilityMessage) {
        this.eligibilityMessage = eligibilityMessage;
    }

    private String eligibilityMessage;

    // Getters & Setters
    public int getQuestionId() { return questionId; }
    public void setQuestionId(int questionId) { this.questionId = questionId; }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public List<String> getOptions() { return options; }
    public void setOptions(List<String> options) { this.options = options; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public Integer getNext() { return next; }
    public void setNext(Integer next) { this.next = next; }
}
