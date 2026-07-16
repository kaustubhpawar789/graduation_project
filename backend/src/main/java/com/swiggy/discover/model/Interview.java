package com.swiggy.discover.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
public class Interview {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String participantName;
    private String participantSegment;
    private String city;
    private LocalDateTime interviewDate;
    
    @Column(columnDefinition = "TEXT")
    private String keyTakeaways;
}
