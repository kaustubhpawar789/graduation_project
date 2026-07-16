package com.swiggy.discover.controller;

import com.swiggy.discover.ai.ConversationAgent;
import com.swiggy.discover.dto.ChatRequest;
import com.swiggy.discover.dto.RecommendationResponse;
import com.swiggy.discover.model.Recommendation;
import com.swiggy.discover.repository.RecommendationRepository;
import com.swiggy.discover.service.CategoryRecommendationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/discover")
public class CategoryDiscoveryController {

    private final CategoryRecommendationService recommendationService;
    private final ConversationAgent conversationAgent;
    private final RecommendationRepository recommendationRepository;

    public CategoryDiscoveryController(CategoryRecommendationService recommendationService,
                                       ConversationAgent conversationAgent,
                                       RecommendationRepository recommendationRepository) {
        this.recommendationService = recommendationService;
        this.conversationAgent = conversationAgent;
        this.recommendationRepository = recommendationRepository;
    }

    @GetMapping("/recommendations/{userId}")
    public ResponseEntity<List<RecommendationResponse>> getRecommendations(@PathVariable Long userId) {
        return ResponseEntity.ok(recommendationService.getRecommendations(userId));
    }

    @PostMapping("/chat")
    public ResponseEntity<?> sendChatMessage(@RequestBody ChatRequest request) {
        String reply = conversationAgent.chat(request);
        Map<String, String> response = new HashMap<>();
        response.put("reply", reply);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/accept/{recId}")
    public ResponseEntity<?> acceptRecommendation(@PathVariable Long recId) {
        Recommendation r = recommendationRepository.findById(recId).orElse(null);
        if (r != null) {
            r.setWasAccepted(true);
            recommendationRepository.save(r);
        }
        return ResponseEntity.ok().build();
    }
}
