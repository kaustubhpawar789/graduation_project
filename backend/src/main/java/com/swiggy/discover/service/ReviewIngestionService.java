package com.swiggy.discover.service;

import com.swiggy.discover.model.Review;
import com.swiggy.discover.repository.ReviewRepository;
import com.swiggy.discover.service.connector.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReviewIngestionService {

    private final ReviewRepository reviewRepository;
    private final RedditConnector redditConnector;
    private final AppStoreConnector appStoreConnector;
    private final PlayStoreConnector playStoreConnector;
    private final MastodonConnector mastodonConnector;
    private final HackerNewsConnector hackerNewsConnector;
    private final ProductReviewConnector productReviewConnector;
    private final QuickCommerceConnector quickCommerceConnector;

    public ReviewIngestionService(ReviewRepository reviewRepository,
                                  RedditConnector redditConnector,
                                  AppStoreConnector appStoreConnector,
                                  PlayStoreConnector playStoreConnector,
                                  MastodonConnector mastodonConnector,
                                  HackerNewsConnector hackerNewsConnector,
                                  ProductReviewConnector productReviewConnector,
                                  QuickCommerceConnector quickCommerceConnector) {
        this.reviewRepository = reviewRepository;
        this.redditConnector = redditConnector;
        this.appStoreConnector = appStoreConnector;
        this.playStoreConnector = playStoreConnector;
        this.mastodonConnector = mastodonConnector;
        this.hackerNewsConnector = hackerNewsConnector;
        this.productReviewConnector = productReviewConnector;
        this.quickCommerceConnector = quickCommerceConnector;
    }

    public List<Review> ingestRealTimeData() {
        // App Store
        appStoreConnector.fetchRecentReviews().forEach(t -> saveReview("App Store", t));
        // Reddit General
        redditConnector.fetchRecentDiscussions("Swiggy Instamart").forEach(t -> saveReview("Reddit", t));
        // Play Store (HTML Scrape)
        playStoreConnector.fetchRecentReviews().forEach(t -> saveReview("Play Store", t));
        // Social Media (Mastodon)
        mastodonConnector.fetchSocialMediaConversations("swiggy instamart").forEach(t -> saveReview("Social Media", t));
        // Community Forums (HackerNews)
        hackerNewsConnector.fetchForumDiscussions("swiggy instamart").forEach(t -> saveReview("Community Forums", t));
        // Product Reviews (Reddit specific)
        productReviewConnector.fetchProductReviews().forEach(t -> saveReview("Product Reviews", t));
        // Quick Commerce (Reddit specific)
        quickCommerceConnector.fetchQuickCommerceDiscussions().forEach(t -> saveReview("Quick Commerce Discussions", t));

        return reviewRepository.findByIsProcessedFalse();
    }

    private void saveReview(String source, String text) {
        String cleaned = text.replaceAll("[^a-zA-Z0-9\\\\s\\.,!?'\\"-]", "").trim();
        if (cleaned.length() > 10) {
            Review r = new Review();
            r.setSource(source);
            r.setRawText(text);
            r.setCleanedText(cleaned);
            r.setRating(0);
            r.setReviewDate(LocalDateTime.now());
            r.setProcessed(false);
            reviewRepository.save(r);
        }
    }
}
