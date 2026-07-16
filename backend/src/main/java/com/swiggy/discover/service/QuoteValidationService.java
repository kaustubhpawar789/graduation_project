package com.swiggy.discover.service;

import com.swiggy.discover.model.Review;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuoteValidationService {

    public QuoteValidationResult validateQuote(String quote, List<Review> allReviews) {
        String normalizedQuote = quote.toLowerCase().replaceAll("[^a-z0-9]", "");
        
        for (Review r : allReviews) {
            if (r.getRawText() != null) {
                String normalizedReview = r.getRawText().toLowerCase().replaceAll("[^a-z0-9]", "");
                if (normalizedReview.contains(normalizedQuote)) {
                    return QuoteValidationResult.VERIFIED;
                }
            }
        }
        return QuoteValidationResult.UNVERIFIED;
    }
}
