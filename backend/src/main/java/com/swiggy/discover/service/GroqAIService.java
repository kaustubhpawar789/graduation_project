package com.swiggy.discover.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
public class GroqAIService {

    private final WebClient webClient;
    private final RateLimiter rateLimiter;
    private final Cache responseCache;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${groq.model}")
    private String model;

    @Value("${groq.max-tokens}")
    private int maxTokens;

    public GroqAIService(
            @Value("${groq.api-key}") String apiKey,
            @Value("${groq.base-url}") String baseUrl,
            RateLimiter rateLimiter,
            CacheManager cacheManager) {
        
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();
        this.rateLimiter = rateLimiter;
        this.responseCache = cacheManager.getCache("groqResponses");
    }

    public String chat(String systemPrompt, String userMessage, double temperature) {
        String cacheKey = (systemPrompt + userMessage).hashCode() + "_" + temperature;
        if (responseCache != null && responseCache.get(cacheKey) != null) {
            return responseCache.get(cacheKey, String.class);
        }

        rateLimiter.acquire();

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("temperature", temperature);
        requestBody.put("max_tokens", maxTokens);
        
        Map<String, String> responseFormat = new HashMap<>();
        responseFormat.put("type", "json_object");
        requestBody.put("response_format", responseFormat);

        requestBody.put("messages", List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userMessage)
        ));

        try {
            String responseStr = webClient.post()
                    .uri("/chat/completions")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode root = objectMapper.readTree(responseStr);
            String content = root.path("choices").get(0).path("message").path("content").asText();

            if (responseCache != null) {
                responseCache.put(cacheKey, content);
            }
            return content;
        } catch (Exception e) {
            throw new RuntimeException("Failed to call Groq API", e);
        }
    }

    public CompletableFuture<String> chatAsync(String systemPrompt, String userMessage, double temperature) {
        return CompletableFuture.supplyAsync(() -> chat(systemPrompt, userMessage, temperature));
    }
}
