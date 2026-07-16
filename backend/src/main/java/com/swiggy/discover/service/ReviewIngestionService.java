package com.swiggy.discover.service;

import com.swiggy.discover.model.Review;
import com.swiggy.discover.repository.ReviewRepository;
import com.swiggy.discover.service.connector.AppStoreConnector;
import com.swiggy.discover.service.connector.RedditConnector;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReviewIngestionService {

    private final ReviewRepository reviewRepository;
    private final RedditConnector redditConnector;
    private final AppStoreConnector appStoreConnector;

    public ReviewIngestionService(ReviewRepository reviewRepository,
                                  RedditConnector redditConnector,
                                  AppStoreConnector appStoreConnector) {
        this.reviewRepository = reviewRepository;
        this.redditConnector = redditConnector;
        this.appStoreConnector = appStoreConnector;
    }

    public List<Review> ingestRealTimeData() {
        // Fetch Live App Store Reviews
        List<String> appStoreTexts = appStoreConnector.fetchRecentReviews();
        for (String text : appStoreTexts) {
            saveReview("App Store", text);
        }

        // Fetch Live Reddit Discussions about Swiggy Instamart
        List<String> redditTexts = redditConnector.fetchRecentDiscussions("Swiggy Instamart");
        for (String text : redditTexts) {
            saveReview("Reddit", text);
        }

        // Return the newly ingested unprocessed reviews
        return reviewRepository.findByIsProcessedFalse();
    }

    private void saveReview(String source, String text) {
        String cleaned = text.replaceAll("[^a-zA-Z0-9\\\\s\\.,!?'\\"-]", "").trim();
        if (cleaned.length() > 10) { // filter out noise
            Review r = new Review();
            r.setSource(source);
            r.setRawText(text);
            r.setCleanedText(cleaned);
            r.setRating(0); // Optional for scraped
            r.setReviewDate(LocalDateTime.now());
            r.setProcessed(false);
            reviewRepository.save(r);
        }
    }

    // Deprecated for Real-Time Pivot
    public List<Review> getUnprocessedReviews() {
        return reviewRepository.findByIsProcessedFalse();
    }
}
