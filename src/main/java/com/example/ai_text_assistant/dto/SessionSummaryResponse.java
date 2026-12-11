package com.example.ai_text_assistant.dto;

import java.time.LocalDateTime;

public class SessionSummaryResponse {

    private String sessionId;
    private LocalDateTime lastMessageAt;
    private String title;
    private Long messageCount;

    public SessionSummaryResponse(
            String sessionId,
            String title,
            LocalDateTime lastMessageAt,
            Long messageCount) {

        this.sessionId = sessionId;
        this.title = title;
        this.lastMessageAt = lastMessageAt;
        this.messageCount = messageCount;
    }

    public String getSessionId() {
        return sessionId;
    }

    public LocalDateTime getLastMessageAt() {
        return lastMessageAt;
    }

    public Long getMessageCount() {
        return messageCount;
    }
    public String getTitle() {
        return title;
    }
}
