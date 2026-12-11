package com.example.ai_text_assistant.controller;

import com.example.ai_text_assistant.dto.ChatHistoryResponse;
import com.example.ai_text_assistant.dto.SessionSummaryResponse;
import com.example.ai_text_assistant.entity.ChatHistory;
import com.example.ai_text_assistant.repository.ChatHistoryRepository;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat-history")
public class ChatHistoryController {

    private final ChatHistoryRepository chatHistoryRepository;

    public ChatHistoryController(
            ChatHistoryRepository chatHistoryRepository) {
        this.chatHistoryRepository = chatHistoryRepository;
    }

    // Get chat history
    @GetMapping("/{sessionId}")
    public List<ChatHistoryResponse> getChatHistory(
            @PathVariable String sessionId) {

        List<ChatHistory> history =
                chatHistoryRepository
                        .findBySessionIdOrderByCreatedAtAsc(sessionId);

        return history.stream()
                .map(chat -> new ChatHistoryResponse(
                        chat.getId(),
                        chat.getQuestion(),
                        chat.getAnswer(),
                        chat.getCreatedAt()
                ))
                .toList();
    }

    // Delete chat history
    @DeleteMapping("/{sessionId}")
    public String deleteChatHistory(
            @PathVariable String sessionId) {

        chatHistoryRepository.deleteBySessionId(sessionId);

        return "Chat history deleted successfully";
    }


    @GetMapping("/sessions")
    public List<SessionSummaryResponse> getAllSessions() {
        return chatHistoryRepository.findAllSessionSummaries();
    }

}
