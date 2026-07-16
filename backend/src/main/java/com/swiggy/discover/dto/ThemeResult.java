package com.swiggy.discover.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ThemeResult {
    private String theme_name;
    private String description;
    private String frequency;
    private String sentiment;
    private List<String> supporting_quotes;
    private BigDecimal confidence;
}
