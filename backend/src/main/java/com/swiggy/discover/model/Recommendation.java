package com.swiggy.discover.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
public class Recommendation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long userId;
    private Long categoryId;
    
    @Column(columnDefinition = "TEXT")
    private String reasoning;
    
    private BigDecimal confidenceScore;
    
    @Column(columnDefinition = "TEXT")
    private String socialProofText;
    
    private Boolean wasAccepted;
    private LocalDateTime createdAt;
}
