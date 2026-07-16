package com.swiggy.discover.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    private String email;
    private String segment;
    private String city;
    private Integer orderCount;
    private LocalDateTime joinedDate;
    private String purchasePattern;
}
