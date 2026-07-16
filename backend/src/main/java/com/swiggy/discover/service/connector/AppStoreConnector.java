package com.swiggy.discover.service.connector;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class AppStoreConnector {

    private final WebClient webClient;
    // Swiggy's App Store ID is 989540920
    private static final String APP_ID = "989540920";

    public AppStoreConnector(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("https://itunes.apple.com").build();
    }

    public List<String> fetchRecentReviews() {
        List<String> reviews = new ArrayList<>();
        try {
            Map response = webClient.get()
                    .uri("/in/rss/customerreviews/id=" + APP_ID + "/sortBy=mostRecent/json")
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response != null && response.containsKey("feed")) {
                Map feed = (Map) response.get("feed");
                List<Map> entries = (List<Map>) feed.get("entry");
                // Skip first entry as it's usually metadata about the app
                for (int i = 1; i < entries.size(); i++) {
                    Map entry = entries.get(i);
                    Map contentObj = (Map) entry.get("content");
                    String text = (String) contentObj.get("label");
                    reviews.add(text);
                    if (reviews.size() >= 15) break; // Limit to latest 15 to avoid overload
                }
            }
        } catch (Exception e) {
            System.err.println("Error fetching App Store data: " + e.getMessage());
        }
        return reviews;
    }
}
