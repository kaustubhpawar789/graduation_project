package com.swiggy.discover.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String source;
    
    @Column(columnDefinition = "TEXT")
    private String rawText;
    
    @Column(columnDefinition = "TEXT")
    private String cleanedText;
    
    private Integer rating;
    private LocalDateTime reviewDate;
    private String language;
    private Boolean isProcessed;
}
