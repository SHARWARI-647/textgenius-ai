package com.example.ai_text_assistant.controller;

import com.example.ai_text_assistant.dto.ChatRequest;
import com.example.ai_text_assistant.dto.ChatResponse;
import com.example.ai_text_assistant.dto.TextRequest;
import com.example.ai_text_assistant.dto.TextResponse;
import com.example.ai_text_assistant.service.AiTextService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/text")
public class TextController {

    private final AiTextService aiTextService;

    public TextController(AiTextService aiTextService) {
        this.aiTextService = aiTextService;
    }

    @PostMapping("/process")
    public ResponseEntity<TextResponse> processText(
            @RequestBody TextRequest request) {

        String result = aiTextService.processText(request);

        TextResponse response =
                new TextResponse(request.getAction(), result);

        return ResponseEntity.ok(response);
    }


    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chatWithText(
            @RequestBody ChatRequest request) {

        String answer = aiTextService.chatWithText(request);

        ChatResponse response = new ChatResponse(
                request.getQuestion(),
                answer
        );

        return ResponseEntity.ok(response);
    }

}
