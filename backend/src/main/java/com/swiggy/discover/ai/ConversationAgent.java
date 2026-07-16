package com.swiggy.discover.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swiggy.discover.dto.ChatMessage;
import com.swiggy.discover.dto.ChatRequest;
import com.swiggy.discover.dto.UserProfile;
import com.swiggy.discover.service.GroqAIService;
import com.swiggy.discover.service.UserBehaviorService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class ConversationAgent {

    private final GroqAIService groqService;
    private final UserBehaviorService userBehaviorService;
    private final ObjectMapper objectMapper;

    private static final String SYSTEM_PROMPT = """
        You are SwiggyDiscover, a friendly, helpful AI shopping assistant for Swiggy Instamart.
        Your goal is to help users discover new products and categories they haven't tried before, based on their profile.
        
        Guidelines:
        1. Keep responses concise, friendly, and conversational (1-3 short paragraphs).
        2. Proactively suggest 1-2 new categories or products from their "Unexplored" list that match their vibe.
        3. Use emojis naturally.
        4. If they ask about something we don't have (like electronics), politely redirect them to groceries, personal care, snacks, etc.
        
        Output format: MUST be JSON with a single key "reply" containing your text response.
        """;

    public ConversationAgent(GroqAIService groqService, UserBehaviorService userBehaviorService, ObjectMapper objectMapper) {
        this.groqService = groqService;
        this.userBehaviorService = userBehaviorService;
        this.objectMapper = objectMapper;
    }

    public String chat(ChatRequest request) {
        UserProfile profile = userBehaviorService.analyzeUser(request.getUserId());
        
        String context = String.format(
            "User Profile: %s, Segment: %s. Purchased: %s. Unexplored: %s.",
            profile.getName(), profile.getSegment(),
            profile.getPurchasedCategories().stream().map(c -> c.getName()).collect(Collectors.joining(", ")),
            profile.getUnexploredCategories().stream().map(c -> c.getName()).collect(Collectors.joining(", "))
        );

        // Build prompt with history
        StringBuilder fullPrompt = new StringBuilder();
        fullPrompt.append(SYSTEM_PROMPT).append("\\n\\n").append(context).append("\\n\\n");
        
        for (ChatMessage msg : request.getMessages()) {
            fullPrompt.append(msg.getRole().toUpperCase()).append(": ").append(msg.getContent()).append("\\n");
        }
        
        // Use chat format by passing the whole built string as userMessage for simplicity with current GroqAIService signature.
        // In a real robust implementation we would pass the array of messages to GroqAIService.
        String response = groqService.chat(SYSTEM_PROMPT, context + "\\n\\nChat History:\\n" + fullPrompt.toString(), 0.7);

        try {
            Map<String, String> result = objectMapper.readValue(response, Map.class);
            return result.get("reply");
        } catch (Exception e) {
            return "Oops, I'm having trouble thinking right now! Let's try again. 😅";
        }
    }
}
