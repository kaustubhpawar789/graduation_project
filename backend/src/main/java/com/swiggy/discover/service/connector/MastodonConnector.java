package com.swiggy.discover.service.connector;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class MastodonConnector {

    private final WebClient webClient;

    public MastodonConnector(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("https://mastodon.social").build();
    }

    public List<String> fetchSocialMediaConversations(String query) {
        List<String> conversations = new ArrayList<>();
        try {
            Map response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v2/search")
                            .queryParam("q", query)
                            .queryParam("type", "statuses")
                            .build())
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response != null && response.containsKey("statuses")) {
                List<Map> statuses = (List<Map>) response.get("statuses");
                for (Map status : statuses) {
                    String contentHtml = (String) status.get("content");
                    if (contentHtml != null) {
                        // Strip HTML tags from Mastodon content
                        String text = contentHtml.replaceAll("<[^>]*>", "").trim();
                        if (!text.isEmpty()) {
                            conversations.add(text);
                        }
                    }
                    if (conversations.size() >= 10) break;
                }
            }
        } catch (Exception e) {
            System.err.println("Error fetching Mastodon data: " + e.getMessage());
        }
        return conversations;
    }
}
