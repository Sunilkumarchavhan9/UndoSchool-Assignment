package com.undooschool.coursesearch.integration;

import com.undooschool.coursesearch.CourseSearchApplication;
import com.undooschool.coursesearch.document.Course;
import com.undooschool.coursesearch.repository.CourseRepository;
import com.undooschool.coursesearch.service.CourseSearchService;
import com.undooschool.coursesearch.service.DataIndexingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.elasticsearch.ElasticsearchContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = CourseSearchApplication.class)
@Testcontainers
class CourseSearchIntegrationTest {

    @Container
    static ElasticsearchContainer elasticsearchContainer = new ElasticsearchContainer("docker.elastic.co/elasticsearch/elasticsearch:8.11.0")
            .withExposedPorts(9200, 9300)
            .withEnv("discovery.type", "single-node")
            .withEnv("xpack.security.enabled", "false")
            .withEnv("ES_JAVA_OPTS", "-Xms512m -Xmx512m");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.elasticsearch.uris", () -> "http://localhost:" + elasticsearchContainer.getMappedPort(9200));
    }

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CourseSearchService courseSearchService;

    @Autowired
    private DataIndexingService dataIndexingService;

    @Autowired
    private ElasticsearchOperations elasticsearchOperations;

    @BeforeEach
    void setUp() {
        // Clean up and re-index test data
        if (elasticsearchOperations.indexOps(Course.class).exists()) {
            elasticsearchOperations.indexOps(Course.class).delete();
        }
        
        // Create test courses
        createTestCourses();
    }

    private void createTestCourses() {
        List<Course> testCourses = List.of(
                Course.builder()
                        .id("1")
                        .title("Advanced Mathematics")
                        .description("Comprehensive math course covering algebra, geometry, and calculus")
                        .category("Math")
                        .type(Course.CourseType.COURSE)
                        .gradeRange("9th-12th")
                        .minAge(14)
                        .maxAge(18)
                        .price(299.99)
                        .nextSessionDate(LocalDateTime.now().plusDays(7))
                        .build(),
                Course.builder()
                        .id("2")
                        .title("Introduction to Physics")
                        .description("Basic physics concepts for beginners")
                        .category("Science")
                        .type(Course.CourseType.COURSE)
                        .gradeRange("6th-8th")
                        .minAge(11)
                        .maxAge(14)
                        .price(199.99)
                        .nextSessionDate(LocalDateTime.now().plusDays(14))
                        .build(),
                Course.builder()
                        .id("3")
                        .title("Art Workshop")
                        .description("Creative art session for all skill levels")
                        .category("Art")
                        .type(Course.CourseType.ONE_TIME)
                        .gradeRange("3rd-6th")
                        .minAge(8)
                        .maxAge(12)
                        .price(49.99)
                        .nextSessionDate(LocalDateTime.now().plusDays(3))
                        .build(),
                Course.builder()
                        .id("4")
                        .title("Coding Club")
                        .description("Weekly coding sessions for young programmers")
                        .category("Technology")
                        .type(Course.CourseType.CLUB)
                        .gradeRange("4th-8th")
                        .minAge(9)
                        .maxAge(14)
                        .price(79.99)
                        .nextSessionDate(LocalDateTime.now().plusDays(5))
                        .build()
        );

        courseRepository.saveAll(testCourses);
        elasticsearchOperations.indexOps(Course.class).refresh();
    }

    @Test
    void testSearchByTitle() {
        // Given
        var searchRequest = com.undooschool.coursesearch.dto.SearchRequestDto.builder()
                .query("math")
                .page(0)
                .size(10)
                .build();

        // When
        var result = courseSearchService.searchCourses(searchRequest);

        // Then
        assertThat(result.getTotal()).isGreaterThan(0);
        assertThat(result.getCourses()).isNotEmpty();
        assertThat(result.getCourses().get(0).getTitle()).containsIgnoringCase("math");
    }

    @Test
    void testSearchByCategory() {
        // Given
        var searchRequest = com.undooschool.coursesearch.dto.SearchRequestDto.builder()
                .category("Science")
                .page(0)
                .size(10)
                .build();

        // When
        var result = courseSearchService.searchCourses(searchRequest);

        // Then
        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getCourses()).hasSize(1);
        assertThat(result.getCourses().get(0).getCategory()).isEqualTo("Science");
    }

    @Test
    void testSearchByPriceRange() {
        // Given
        var searchRequest = com.undooschool.coursesearch.dto.SearchRequestDto.builder()
                .minPrice(50.0)
                .maxPrice(200.0)
                .page(0)
                .size(10)
                .build();

        // When
        var result = courseSearchService.searchCourses(searchRequest);

        // Then
        assertThat(result.getTotal()).isGreaterThan(0);
        result.getCourses().forEach(course -> {
            assertThat(course.getPrice()).isBetween(50.0, 200.0);
        });
    }

    @Test
    void testSearchByAgeRange() {
        // Given
        var searchRequest = com.undooschool.coursesearch.dto.SearchRequestDto.builder()
                .minAge(10)
                .maxAge(15)
                .page(0)
                .size(10)
                .build();

        // When
        var result = courseSearchService.searchCourses(searchRequest);

        // Then
        assertThat(result.getTotal()).isGreaterThan(0);
        result.getCourses().forEach(course -> {
            assertThat(course.getMinAge()).isLessThanOrEqualTo(15);
            assertThat(course.getMaxAge()).isGreaterThanOrEqualTo(10);
        });
    }

    @Test
    void testSearchByType() {
        // Given
        var searchRequest = com.undooschool.coursesearch.dto.SearchRequestDto.builder()
                .type("COURSE")
                .page(0)
                .size(10)
                .build();

        // When
        var result = courseSearchService.searchCourses(searchRequest);

        // Then
        assertThat(result.getTotal()).isGreaterThan(0);
        result.getCourses().forEach(course -> {
            assertThat(course.getType()).isEqualTo(Course.CourseType.COURSE);
        });
    }

    @Test
    void testSortByPriceAscending() {
        // Given
        var searchRequest = com.undooschool.coursesearch.dto.SearchRequestDto.builder()
                .sort("priceAsc")
                .page(0)
                .size(10)
                .build();

        // When
        var result = courseSearchService.searchCourses(searchRequest);

        // Then
        assertThat(result.getTotal()).isGreaterThan(0);
        List<Double> prices = result.getCourses().stream()
                .map(Course::getPrice)
                .toList();
        
        // Verify prices are in ascending order
        for (int i = 1; i < prices.size(); i++) {
            assertThat(prices.get(i)).isGreaterThanOrEqualTo(prices.get(i - 1));
        }
    }

    @Test
    void testSortByPriceDescending() {
        // Given
        var searchRequest = com.undooschool.coursesearch.dto.SearchRequestDto.builder()
                .sort("priceDesc")
                .page(0)
                .size(10)
                .build();

        // When
        var result = courseSearchService.searchCourses(searchRequest);

        // Then
        assertThat(result.getTotal()).isGreaterThan(0);
        List<Double> prices = result.getCourses().stream()
                .map(Course::getPrice)
                .toList();
        
        // Verify prices are in descending order
        for (int i = 1; i < prices.size(); i++) {
            assertThat(prices.get(i)).isLessThanOrEqualTo(prices.get(i - 1));
        }
    }

    @Test
    void testPagination() {
        // Given
        var searchRequest = com.undooschool.coursesearch.dto.SearchRequestDto.builder()
                .page(0)
                .size(2)
                .build();

        // When
        var result = courseSearchService.searchCourses(searchRequest);

        // Then
        assertThat(result.getTotal()).isGreaterThan(2);
        assertThat(result.getCourses()).hasSize(2);
        assertThat(result.getPage()).isEqualTo(0);
        assertThat(result.getSize()).isEqualTo(2);
    }

    @Test
    void testFuzzySearch() {
        // Given
        String queryWithTypo = "mathematcs"; // Intentionally misspelled

        // When
        var result = courseSearchService.fuzzySearch(queryWithTypo, 0, 10);

        // Then
        assertThat(result.getTotal()).isGreaterThan(0);
        assertThat(result.getCourses()).isNotEmpty();
        // Should find "Advanced Mathematics" despite the typo
        assertThat(result.getCourses().get(0).getTitle()).containsIgnoringCase("math");
    }

    @Test
    void testAutocompleteSuggestions() {
        // Given
        String partialQuery = "math";

        // When
        var suggestions = courseSearchService.getAutocompleteSuggestions(partialQuery, 5);

        // Then
        assertThat(suggestions).isNotEmpty();
        assertThat(suggestions.get(0)).containsIgnoringCase("math");
    }

    @Test
    void testComplexSearchWithMultipleFilters() {
        // Given
        var searchRequest = com.undooschool.coursesearch.dto.SearchRequestDto.builder()
                .query("course")
                .category("Science")
                .minPrice(100.0)
                .maxPrice(300.0)
                .minAge(10)
                .maxAge(16)
                .type("COURSE")
                .sort("priceAsc")
                .page(0)
                .size(10)
                .build();

        // When
        var result = courseSearchService.searchCourses(searchRequest);

        // Then
        assertThat(result.getTotal()).isGreaterThan(0);
        result.getCourses().forEach(course -> {
            assertThat(course.getCategory()).isEqualTo("Science");
            assertThat(course.getPrice()).isBetween(100.0, 300.0);
            assertThat(course.getMinAge()).isLessThanOrEqualTo(16);
            assertThat(course.getMaxAge()).isGreaterThanOrEqualTo(10);
            assertThat(course.getType()).isEqualTo(Course.CourseType.COURSE);
        });
    }
}
