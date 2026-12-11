
package com.example.ai_text_assistant.service;

import com.example.ai_text_assistant.dto.ChatRequest;
import com.example.ai_text_assistant.dto.TextRequest;
import com.example.ai_text_assistant.entity.ChatHistory;
import com.example.ai_text_assistant.repository.ChatHistoryRepository;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AiTextService {

    private final ChatClient chatClient;
    private final ChatHistoryRepository chatHistoryRepository;

    public AiTextService(
            ChatClient.Builder chatClientBuilder,
            ChatHistoryRepository chatHistoryRepository) {

        this.chatClient = chatClientBuilder.build();
        this.chatHistoryRepository = chatHistoryRepository;
    }

    // Text processing feature
    public String processText(TextRequest request) {

        String text = request.getText();
        String action = request.getAction();

        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Text cannot be empty");
        }

        if (action == null || action.isBlank()) {
            throw new IllegalArgumentException("Action cannot be empty");
        }

        String prompt;

        switch (action.toUpperCase()) {

            case "SUMMARIZE":
                prompt = "Summarize the following text in simple language:\n" + text;
                break;

            case "EXPLAIN":
                prompt = "Explain the following text in very simple English:\n" + text;
                break;

            case "KEY_POINTS":
                prompt = "Extract the important key points from this text:\n" + text;
                break;

            case "GENERATE_TITLE":
                prompt = " Generate one short and meaningful title for the following text. Return only the title.Do not provide multiple options or explanations.Text:" + text;
                break;

            default:
                throw new IllegalArgumentException("Invalid action");
        }

        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }

    // Chat with text and save conversation in MySQL
    public String chatWithText(ChatRequest request) {

        String sessionId = request.getSessionId();
        String text = request.getText();
        String question = request.getQuestion();

        if (sessionId == null || sessionId.isBlank()) {
            throw new IllegalArgumentException("Session ID cannot be empty");
        }

        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Text cannot be empty");
        }

        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("Question cannot be empty");
        }

        // Retrieve previous conversation
        List<ChatHistory> history =
                chatHistoryRepository
                        .findBySessionIdOrderByCreatedAtAsc(sessionId);

        // Generate title only for the first message
        String title;

        if (history.isEmpty()) {

            String generatedTitle = chatClient.prompt()
                    .user("""
                            Generate a short, meaningful title
                            for this conversation.

                            User question: %s

                            Return only the title.
                            Maximum 6 words.
                            """.formatted(question))
                    .call()
                    .content();

            title = generatedTitle == null
                    ? ""
                    : generatedTitle.trim();

            if (title.isBlank()) {
                title = question.length() > 50
                        ? question.substring(0, 50)
                        : question;
            }

        } else {

            title = history.get(0).getTitle();

            if (title == null || title.isBlank()) {
                title = question.length() > 50
                        ? question.substring(0, 50)
                        : question;
            }
        }

        // Prepare previous conversation
        StringBuilder previousConversation = new StringBuilder();

        for (ChatHistory chat : history) {

            previousConversation.append("Question: ")
                    .append(chat.getQuestion())
                    .append("\nAnswer: ")
                    .append(chat.getAnswer())
                    .append("\n\n");
        }

        // Create AI prompt
        String prompt = """
                You are a helpful AI assistant.

                Answer the user's question using the provided text
                and previous conversation.

                TEXT:
                %s

                PREVIOUS CONVERSATION:
                %s

                CURRENT QUESTION:
                %s

                Answer in simple English.
                If the text does not contain the answer, say so.
                """.formatted(
                text,
                previousConversation,
                question
        );

        // Generate AI response
        String answer = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        // Save conversation in MySQL
        ChatHistory chatHistory = new ChatHistory();

        chatHistory.setSessionId(sessionId);
        chatHistory.setTitle(title);
        chatHistory.setText(text);
        chatHistory.setQuestion(question);
        chatHistory.setAnswer(answer);

        chatHistoryRepository.save(chatHistory);

        return answer;
    }
}
