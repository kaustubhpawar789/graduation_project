package com.swiggy.discover.service.connector;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class QuickCommerceConnector {

    private final WebClient webClient;

    public QuickCommerceConnector(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("https://www.reddit.com")
                .defaultHeader("User-Agent", "SwiggyDiscover/1.0.0")
                .build();
    }

    public List<String> fetchQuickCommerceDiscussions() {
        List<String> discussions = new ArrayList<>();
        try {
            // Target macro quick commerce topics
            String query = "swiggy instamart quick commerce business";
            Map response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/search.json")
                            .queryParam("q", query)
                            .queryParam("sort", "new")
                            .queryParam("limit", "10")
                            .build())
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response != null && response.containsKey("data")) {
                Map data = (Map) response.get("data");
                List<Map> children = (List<Map>) data.get("children");
                for (Map child : children) {
                    Map postData = (Map) child.get("data");
                    String title = (String) postData.get("title");
                    String selftext = (String) postData.get("selftext");
                    
                    String content = title;
                    if (selftext != null && !selftext.isEmpty()) {
                        content += " - " + selftext;
                    }
                    discussions.add(content);
                }
            }
        } catch (Exception e) {
            System.err.println("Error fetching Reddit Q-Commerce data: " + e.getMessage());
        }
        return discussions;
    }
}
