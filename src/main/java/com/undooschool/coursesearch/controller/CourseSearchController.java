package com.undooschool.coursesearch.controller;

import com.undooschool.coursesearch.dto.SearchRequestDto;
import com.undooschool.coursesearch.dto.SearchResponseDto;
import com.undooschool.coursesearch.service.CourseSearchService;
import com.undooschool.coursesearch.service.DataIndexingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CourseSearchController {

    private final CourseSearchService courseSearchService;
    private final DataIndexingService dataIndexingService;


    @GetMapping("/search")
    public ResponseEntity<SearchResponseDto> searchCourses(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false, defaultValue = "upcoming") String sort,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size) {

        try {
            log.info("Search request - q: {}, minAge: {}, maxAge: {}, category: {}, type: {}, " +
                    "minPrice: {}, maxPrice: {}, startDate: {}, sort: {}, page: {}, size: {}",
                    q, minAge, maxAge, category, type, minPrice, maxPrice, startDate, sort, page, size);

            if (page < 0) page = 0;
            if (size <= 0 || size > 100) size = 10;
            SearchRequestDto searchRequest = SearchRequestDto.builder()
                    .query(q)
                    .minAge(minAge)
                    .maxAge(maxAge)
                    .category(category)
                    .type(type)
                    .minPrice(minPrice)
                    .maxPrice(maxPrice)
                    .startDate(startDate)
                    .sort(sort)
                    .page(page)
                    .size(size)
                    .build();

            SearchResponseDto response = courseSearchService.searchCourses(searchRequest);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error in search endpoint: ", e);
            return ResponseEntity.internalServerError()
                    .body(SearchResponseDto.builder()
                            .total(0)
                            .courses(List.of())
                            .page(page)
                            .size(size)
                            .build());
        }
    }


    @GetMapping("/search/suggest")
    public ResponseEntity<List<String>> getAutocompleteSuggestions(
            @RequestParam String q,
            @RequestParam(required = false, defaultValue = "10") int size) {

        try {
            log.info("Autocomplete request - q: {}, size: {}", q, size);

            if (q == null || q.trim().isEmpty()) {
                return ResponseEntity.ok(List.of());
            }

            if (size <= 0 || size > 50) size = 10;

            List<String> suggestions = courseSearchService.getAutocompleteSuggestions(q.trim(), size);

            return ResponseEntity.ok(suggestions);

        } catch (Exception e) {
            log.error("Error in autocomplete endpoint: ", e);
            return ResponseEntity.internalServerError().body(List.of());
        }
    }


    @GetMapping("/search/fuzzy")
    public ResponseEntity<SearchResponseDto> fuzzySearch(
            @RequestParam String q,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size) {

        try {
            log.info("Fuzzy search request - q: {}, page: {}, size: {}", q, page, size);

            if (q == null || q.trim().isEmpty()) {
                return ResponseEntity.ok(SearchResponseDto.builder()
                        .total(0)
                        .courses(List.of())
                        .page(page)
                        .size(size)
                        .build());
            }

            if (page < 0) page = 0;
            if (size <= 0 || size > 100) size = 10;

            SearchResponseDto response = courseSearchService.fuzzySearch(q.trim(), page, size);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error in fuzzy search endpoint: ", e);
            return ResponseEntity.internalServerError()
                    .body(SearchResponseDto.builder()
                            .total(0)
                            .courses(List.of())
                            .page(page)
                            .size(size)
                            .build());
        }
    }


    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Course Search API is running!");
    }


    @PostMapping("/admin/reindex")
    public ResponseEntity<String> reindexData() {
        try {
            log.info("Manual re-indexing requested");
            dataIndexingService.reindexAllData();
            return ResponseEntity.ok("Data re-indexed successfully");
        } catch (Exception e) {
            log.error("Error during manual re-indexing: ", e);
            return ResponseEntity.internalServerError()
                    .body("Failed to re-index data: " + e.getMessage());
        }
    }


    @GetMapping("/categories")
    public ResponseEntity<List<String>> getCategories() {
        try {

            List<String> categories = List.of(
                    "Math", "Science", "Art", "Music", "Sports", "Language", 
                    "Technology", "History", "Literature", "Cooking", "Dance", "Theater"
            );
            return ResponseEntity.ok(categories);
        } catch (Exception e) {
            log.error("Error getting categories: ", e);
            return ResponseEntity.internalServerError().body(List.of());
        }
    }


    @GetMapping("/types")
    public ResponseEntity<List<String>> getCourseTypes() {
        try {
            List<String> types = List.of("ONE_TIME", "COURSE", "CLUB");
            return ResponseEntity.ok(types);
        } catch (Exception e) {
            log.error("Error getting course types: ", e);
            return ResponseEntity.internalServerError().body(List.of());
        }
    }
}
