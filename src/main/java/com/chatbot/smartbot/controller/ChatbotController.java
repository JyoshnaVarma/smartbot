package com.chatbot.smartbot.controller;

import com.chatbot.smartbot.service.OllamaService;
import com.chatbot.smartbot.service.OpenAIService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatbotController {

    private final OllamaService ollamaService;
    private final OpenAIService openAIService;

    public ChatbotController(OllamaService ollamaService, OpenAIService openAIService) {
        this.ollamaService = ollamaService;
        this.openAIService = openAIService;
    }

    @PostMapping("/message")
    public String chat(@RequestBody String message) {
        try {
            return ollamaService.getResponse(message);
        } catch (Exception e) {
            return openAIService.getResponse(message);
        }
    }
}