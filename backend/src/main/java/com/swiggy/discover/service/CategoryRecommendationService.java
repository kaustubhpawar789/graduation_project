package com.swiggy.discover.service;

import com.swiggy.discover.ai.CategoryRecommendationAgent;
import com.swiggy.discover.dto.RecommendationResponse;
import com.swiggy.discover.dto.UserProfile;
import com.swiggy.discover.model.Recommendation;
import com.swiggy.discover.repository.RecommendationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CategoryRecommendationService {

    private final UserBehaviorService userBehaviorService;
    private final CategoryRecommendationAgent recommendationAgent;
    private final RecommendationRepository recommendationRepository;

    public CategoryRecommendationService(UserBehaviorService userBehaviorService,
                                         CategoryRecommendationAgent recommendationAgent,
                                         RecommendationRepository recommendationRepository) {
        this.userBehaviorService = userBehaviorService;
        this.recommendationAgent = recommendationAgent;
        this.recommendationRepository = recommendationRepository;
    }

    @Transactional
    public List<RecommendationResponse> getRecommendations(Long userId) {
        // 1. Get user profile
        UserProfile profile = userBehaviorService.analyzeUser(userId);

        // 2. Call AI Agent
        List<RecommendationResponse> aiRecs = recommendationAgent.getRecommendations(profile);

        // 3. Save recommendations to DB
        for (RecommendationResponse rec : aiRecs) {
            Recommendation r = new Recommendation();
            r.setUserId(userId);
            r.setCategoryId(rec.getCategoryId());
            r.setReasoning(rec.getReasoning());
            r.setConfidenceScore(rec.getConfidenceScore());
            r.setSocialProofText(rec.getSocialProofText());
            r.setCreatedAt(LocalDateTime.now());
            r.setWasAccepted(false);
            recommendationRepository.save(r);
        }

        // Return top recommendations
        return aiRecs;
    }
}
