package com.pstech.ai_assistant.service;

import com.pstech.ai_assistant.model.Chat;
import com.pstech.ai_assistant.repository.ChatRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import java.util.*;

@Service
public class OllamaService {

    @Value("${ollama.base-url}")
    private String ollamaBaseUrl;

    @Value("${ollama.model}")
    private String model;

    private final ChatRepository chatRepository;
    private final RestTemplate restTemplate;

    public OllamaService(ChatRepository chatRepository) {
        this.chatRepository = chatRepository;
        this.restTemplate = new RestTemplate();
    }

    public String chat(String userMessage) {
        // Build request body
        Map<String, Object> body = new HashMap<>();
        body.put("model", model);
        String dateContext = "Today's date is " + java.time.LocalDate.now() + ". ";
        body.put("prompt", dateContext + userMessage);
        body.put("stream", false);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        // Call Ollama API
        ResponseEntity<?> response = restTemplate.postForEntity(
            ollamaBaseUrl + "/api/generate",
            request,
            Map.class
        );

        String aiResponse = response.getBody() != null ? 
            (String) ((Map<String, Object>) response.getBody()).get("response") : "No response";

        // Save to database
        Chat chat = new Chat();
        chat.setUserMessage(userMessage);
        chat.setAiResponse(aiResponse);
        chatRepository.save(chat);

        return aiResponse;
    }

    public List<Chat> getHistory() {
        return chatRepository.findAllByOrderByTimestampDesc();
    }
}