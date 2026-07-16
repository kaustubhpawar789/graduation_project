package com.swiggy.discover.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class InterviewInsight {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long interviewId;
    private String insightType;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(columnDefinition = "TEXT")
    private String quote;
}
