package com.swiggy.discover.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.swiggy.discover.dto.ThemeResult;
import com.swiggy.discover.model.Review;
import com.swiggy.discover.service.GroqAIService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class ThemeExtractionAgent {

    private final GroqAIService groqService;
    private final ObjectMapper objectMapper;

    private static final String SYSTEM_PROMPT = """
        You are an expert product researcher analyzing user reviews for Swiggy Instamart,
        India's leading quick-commerce platform.

        Your task: Identify recurring THEMES from user reviews that relate to:
        1. Why users buy from the same categories repeatedly
        2. What prevents users from exploring new categories
        3. How users discover products on the platform
        4. What role habits play in shopping behavior
        5. What frustrations emerge about product discovery
        6. Trust and social proof needs

        For each theme, provide:
        - theme_name: Short descriptive name
        - description: 2-3 sentence explanation
        - frequency: How many reviews mention this (estimate)
        - sentiment: POSITIVE, NEGATIVE, NEUTRAL, or MIXED
        - supporting_quotes: 3-5 EXACT quotes from the reviews (must be verbatim)
        - confidence: 0.0 to 1.0

        Return JSON format with a top level "themes" array containing the theme objects.
        Include 5-8 themes.
        CRITICAL: Quotes MUST be exact text from the reviews provided. Do not fabricate.
        """;

    public ThemeExtractionAgent(GroqAIService groqService, ObjectMapper objectMapper) {
        this.groqService = groqService;
        this.objectMapper = objectMapper;
    }

    public List<ThemeResult> extractThemes(List<Review> reviews) {
        String reviewText = reviews.stream()
            .map(r -> "[Rating:" + r.getRating() + "] " + r.getCleanedText())
            .collect(Collectors.joining("\\n---\\n"));

        String response = groqService.chat(SYSTEM_PROMPT, reviewText, 0.3);
        try {
            Map<String, List<ThemeResult>> result = objectMapper.readValue(
                response, new TypeReference<Map<String, List<ThemeResult>>>() {}
            );
            return result.get("themes");
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to parse themes JSON from AI", e);
        }
    }
}
