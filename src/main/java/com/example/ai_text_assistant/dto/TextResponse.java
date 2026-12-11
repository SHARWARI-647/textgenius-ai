package com.example.ai_text_assistant.dto;


public class TextResponse {

    private String action;
    private String result;

    public TextResponse(String action, String result) {
        this.action = action;
        this.result = result;
    }

    public String getAction() {
        return action;
    }

    public String getResult() {
        return result;
    }
}
