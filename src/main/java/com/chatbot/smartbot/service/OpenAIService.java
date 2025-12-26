package com.chatbot.smartbot.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Service
public class OpenAIService {

    @Value("${openai.api.key:}")
    private String apiKey;

    private final WebClient webClient = WebClient.builder()
            .baseUrl("https://api.openai.com/v1")
            .build();

    /**
     * This method is REQUIRED by your controller
     */
    public String getResponse(String message) {
        return getChatResponse(message);
    }

    /**
     * Actual OpenAI API call
     */
    public String getChatResponse(String prompt) {
        if (apiKey == null || apiKey.isBlank()) {
            return "OpenAI API key not configured.";
        }

        try {
            Map<String, Object> requestBody = Map.of(
                    "model", "gpt-3.5-turbo",
                    "messages", List.of(
                            Map.of(
                                    "role", "user",
                                    "content", prompt
                            )
                    ),
                    "temperature", 0.7
            );

            Map response = webClient.post()
                    .uri("/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response == null) {
                return "No response from OpenAI.";
            }

            List choices = (List) response.get("choices");
            if (choices == null || choices.isEmpty()) {
                return "Empty response from OpenAI.";
            }

            Map choice = (Map) choices.get(0);
            Map messageObj = (Map) choice.get("message");

            return messageObj.get("content").toString();

        } catch (Exception e) {
            return "ERROR calling OpenAI API: " + e.getMessage();
        }
    }
}