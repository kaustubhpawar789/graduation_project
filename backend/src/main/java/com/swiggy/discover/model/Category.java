package com.swiggy.discover.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    private String slug;
    private String iconEmoji;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    private Long parentId;
    private Boolean isActive;
}
