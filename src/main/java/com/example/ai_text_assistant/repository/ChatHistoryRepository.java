package com.example.ai_text_assistant.repository;


import com.example.ai_text_assistant.entity.ChatHistory;
import com.example.ai_text_assistant.dto.SessionSummaryResponse;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ChatHistoryRepository
        extends JpaRepository<ChatHistory, Long> {

    List<ChatHistory> findBySessionIdOrderByCreatedAtAsc(
            String sessionId);

    @Transactional
    void deleteBySessionId(String sessionId);


    @Query("""
    SELECT new com.example.ai_text_assistant.dto.SessionSummaryResponse(
        c.sessionId,
        c.title,
        MAX(c.createdAt),
        COUNT(c.id)
    )
    FROM ChatHistory c
    GROUP BY c.sessionId, c.title
    ORDER BY MAX(c.createdAt) DESC
""")
    List<SessionSummaryResponse> findAllSessionSummaries();
}
