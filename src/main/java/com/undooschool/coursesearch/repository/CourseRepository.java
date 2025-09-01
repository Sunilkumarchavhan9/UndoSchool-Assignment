package com.undooschool.coursesearch.repository;

import com.undooschool.coursesearch.document.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CourseRepository extends ElasticsearchRepository<Course, String> {


    List<Course> findByCategory(String category);

    List<Course> findByType(Course.CourseType type);
    List<Course> findByPriceBetween(Double minPrice, Double maxPrice);
    List<Course> findByMinAgeLessThanEqualAndMaxAgeGreaterThanEqual(Integer maxAge, Integer minAge);
    List<Course> findByNextSessionDateAfter(LocalDateTime date);
    @Query("{\"multi_match\": {\"query\": \"?0\", \"fields\": [\"title^2\", \"description\"]}}")
    Page<Course> searchByTitleAndDescription(String query, Pageable pageable);
    @Query("{\"bool\": {\"must\": [" +
            "{\"multi_match\": {\"query\": \"?0\", \"fields\": [\"title^2\", \"description\"]}}," +
            "{\"range\": {\"price\": {\"gte\": ?1, \"lte\": ?2}}}," +
            "{\"range\": {\"minAge\": {\"lte\": ?3}}}," +
            "{\"range\": {\"maxAge\": {\"gte\": ?4}}}," +
            "{\"range\": {\"nextSessionDate\": {\"gte\": \"?5\"}}}" +
            "], \"filter\": [" +
            "{\"term\": {\"category\": \"?6\"}}," +
            "{\"term\": {\"type\": \"?7\"}}" +
            "]}}")
    Page<Course> searchWithFilters(String query, Double minPrice, Double maxPrice, 
                                  Integer maxAge, Integer minAge, String startDate,
                                  String category, String type, Pageable pageable);
}
