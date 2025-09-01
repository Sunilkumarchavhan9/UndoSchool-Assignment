package com.undooschool.coursesearch.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchRequestDto {
    
    private String query;
    private Integer minAge;
    private Integer maxAge;
    private String category;
    private String type;
    private Double minPrice;
    private Double maxPrice;
    private LocalDateTime startDate;
    private String sort;
    
    @Builder.Default
    private int page = 0;
    
    @Builder.Default
    private int size = 10;
}
