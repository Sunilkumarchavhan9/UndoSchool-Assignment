package com.undooschool.coursesearch.dto;

import com.undooschool.coursesearch.document.Course;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchResponseDto {
    
    private long total;
    private List<Course> courses;
    private int page;
    private int size;
}
