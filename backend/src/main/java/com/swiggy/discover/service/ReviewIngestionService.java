package com.swiggy.discover.service;

import com.swiggy.discover.model.Review;
import com.swiggy.discover.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewIngestionService {

    private final ReviewRepository reviewRepository;

    public ReviewIngestionService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    @Transactional
    public int ingestFromSeedData() {
        List<Review> unprocessed = reviewRepository.findByIsProcessedFalse();
        for (Review r : unprocessed) {
            cleanAndNormalize(r);
            reviewRepository.save(r);
        }
        return unprocessed.size();
    }

    private void cleanAndNormalize(Review review) {
        if (review.getRawText() != null) {
            // Basic scrubbing/normalization
            String cleanText = review.getRawText()
                .replaceAll("[^a-zA-Z0-9\\\\s.,!?-]", "")
                .trim();
            review.setCleanedText(cleanText);
            review.setLanguage("en"); // hardcoded for simplicity
        }
    }
}
