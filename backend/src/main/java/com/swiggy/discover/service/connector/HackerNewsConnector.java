package com.swiggy.discover.service.connector;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class HackerNewsConnector {

    private final WebClient webClient;

    public HackerNewsConnector(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("https://hn.algolia.com").build();
    }

    public List<String> fetchForumDiscussions(String query) {
        List<String> discussions = new ArrayList<>();
        try {
            Map response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/search")
                            .queryParam("query", query)
                            .build())
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response != null && response.containsKey("hits")) {
                List<Map> hits = (List<Map>) response.get("hits");
                for (Map hit : hits) {
                    String title = (String) hit.get("title");
                    String commentText = (String) hit.get("comment_text");
                    
                    if (title != null && !title.isEmpty()) {
                        discussions.add(title);
                    } else if (commentText != null && !commentText.isEmpty()) {
                        // Strip HTML tags if any
                        discussions.add(commentText.replaceAll("<[^>]*>", "").trim());
                    }
                    if (discussions.size() >= 10) break;
                }
            }
        } catch (Exception e) {
            System.err.println("Error fetching HackerNews data: " + e.getMessage());
        }
        return discussions;
    }
}
