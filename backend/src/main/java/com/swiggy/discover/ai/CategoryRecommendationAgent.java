package com.swiggy.discover.ai;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.swiggy.discover.dto.RecommendationResponse;
import com.swiggy.discover.dto.UserProfile;
import com.swiggy.discover.service.GroqAIService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class CategoryRecommendationAgent {

    private final GroqAIService groqService;
    private final ObjectMapper objectMapper;

    private static final String SYSTEM_PROMPT = """
        You are an expert personalized shopping assistant for Swiggy Instamart.
        Your goal is to recommend NEW categories for a user to explore based on their past purchase history.
        
        You will receive:
        - User's segment and city
        - Categories they frequently purchase from
        - Categories they have never purchased from
        
        Task: 
        Select 3 to 5 categories from the "Unexplored" list that the user is highly likely to be interested in.
        
        For each recommended category, provide:
        - categoryId: The ID of the recommended category
        - reasoning: 1-2 sentences explaining why this makes sense for them (e.g., "Since you buy fresh vegetables, you might also like organic pantry staples.")
        - confidenceScore: 0.0 to 1.0
        - socialProofText: A catchy, trust-building phrase (e.g., "Popular among users in Bangalore", "Top rated by health-conscious shoppers")
        
        Return JSON format with a top-level "recommendations" array containing these objects.
        Do NOT recommend categories they have already purchased.
        """;

    public CategoryRecommendationAgent(GroqAIService groqService, ObjectMapper objectMapper) {
        this.groqService = groqService;
        this.objectMapper = objectMapper;
    }

    public List<RecommendationResponse> getRecommendations(UserProfile profile) {
        String purchased = profile.getPurchasedCategories().stream()
            .map(c -> c.getId() + ":" + c.getName())
            .collect(Collectors.joining(", "));
            
        String unexplored = profile.getUnexploredCategories().stream()
            .map(c -> c.getId() + ":" + c.getName())
            .collect(Collectors.joining(", "));

        String userContext = String.format(
            "Segment: %s\\nCity: %s\\nPurchased: %s\\nUnexplored: %s",
            profile.getSegment(), profile.getCity(), purchased, unexplored
        );

        String response = groqService.chat(SYSTEM_PROMPT, userContext, 0.4);
        
        try {
            Map<String, List<RecommendationResponse>> result = objectMapper.readValue(
                response, new TypeReference<Map<String, List<RecommendationResponse>>>() {}
            );
            return result.get("recommendations");
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse recommendation JSON from AI", e);
        }
    }
}
