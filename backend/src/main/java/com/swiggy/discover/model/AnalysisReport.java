package com.swiggy.discover.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
public class AnalysisReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String title;
    private LocalDateTime generatedAt;
    private Integer totalReviewsAnalyzed;
    
    @Column(columnDefinition = "TEXT")
    private String summary;
    
    private String status;
}
