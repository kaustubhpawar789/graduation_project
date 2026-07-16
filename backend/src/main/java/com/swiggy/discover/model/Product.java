package com.swiggy.discover.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Entity
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    private String brand;
    private Long categoryId;
    private BigDecimal price;
    private String imageUrl;
    private BigDecimal avgRating;
    private String unitSize;
}
