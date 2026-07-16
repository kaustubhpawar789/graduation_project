package com.swiggy.discover.dto;

import lombok.Data;
import java.util.List;

@Data
public class InterviewRequest {
    private String participantName;
    private String participantSegment;
    private String city;
    private String keyTakeaways;
    private List<InsightRequest> insights;

    @Data
    public static class InsightRequest {
        private String insightType;
        private String description;
        private String quote;
    }
}
