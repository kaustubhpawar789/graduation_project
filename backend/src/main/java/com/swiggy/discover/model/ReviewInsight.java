package com.swiggy.discover.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Entity
public class ReviewInsight {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long reportId;
    private String theme;
    
    @Column(columnDefinition = "TEXT")
    private String insightText;
    
    @Column(columnDefinition = "TEXT")
    private String supportingQuotes;
    
    private String sentiment;
    private BigDecimal confidence;
    private String categoryRelevance;
}
