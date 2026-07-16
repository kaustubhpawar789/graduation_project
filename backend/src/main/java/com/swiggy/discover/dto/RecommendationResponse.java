package com.swiggy.discover.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class RecommendationResponse {
    private Long categoryId;
    private String reasoning;
    private BigDecimal confidenceScore;
    private String socialProofText;
}
