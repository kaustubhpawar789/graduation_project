package com.swiggy.discover.dto;

import com.swiggy.discover.model.Category;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class UserProfile {
    private Long userId;
    private String name;
    private String segment;
    private String city;
    private List<Category> purchasedCategories;
    private List<Category> unexploredCategories;
    private Map<Long, Integer> categoryFrequency;
    private Double discoveryScore;
}
