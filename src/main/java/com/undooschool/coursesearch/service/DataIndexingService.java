package com.undooschool.coursesearch.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.undooschool.coursesearch.document.Course;
import com.undooschool.coursesearch.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DataIndexingService implements CommandLineRunner {

    private final CourseRepository courseRepository;
    private final ElasticsearchOperations elasticsearchOperations;
    private final ObjectMapper objectMapper;

    @Override
    public void run(String... args) throws Exception {
        try {
            if (courseRepository.count() > 0) {
                log.info("Courses already indexed. Skipping data indexing.");
                return;
            }

            log.info("Starting data indexing process...");
            createIndexIfNotExists();
            List<Course> courses = loadSampleData();
            indexCourses(courses);
            
            log.info("Data indexing completed successfully. Indexed {} courses.", courses.size());
            
        } catch (Exception e) {
            log.error("Error during data indexing: ", e);
            throw e;
        }
    }

    private void createIndexIfNotExists() {
        try {
            if (!elasticsearchOperations.indexOps(Course.class).exists()) {
                elasticsearchOperations.indexOps(Course.class).create();
                log.info("Created 'courses' index");
            } else {
                log.info("'courses' index already exists");
            }
        } catch (Exception e) {
            log.error("Error creating index: ", e);
        }
    }

    private List<Course> loadSampleData() throws IOException {
        log.info("Loading sample data from sample-courses.json...");
        
        ClassPathResource resource = new ClassPathResource("sample-courses.json");
        if (!resource.exists()) {
            throw new IOException("Sample data file 'sample-courses.json' not found in classpath");
        }

        try (InputStream inputStream = resource.getInputStream()) {
            List<Course> courses = objectMapper.readValue(inputStream, new TypeReference<List<Course>>() {});
            return courses;
        }
    }


    private void indexCourses(List<Course> courses) {
        log.info("Indexing {} courses into Elasticsearch...", courses.size());
        
        try {
            courseRepository.saveAll(courses);
            elasticsearchOperations.indexOps(IndexCoordinates.of("courses")).refresh();
            
            log.info("Successfully indexed {} courses", courses.size());
            
        } catch (Exception e) {
            log.error("Error indexing courses: ", e);
            throw new RuntimeException("Failed to index courses", e);
        }
    }


    public void reindexAllData() {
        try {
            log.info("Starting re-indexing process...");
            
            if (elasticsearchOperations.indexOps(Course.class).exists()) {
                elasticsearchOperations.indexOps(Course.class).delete();
                log.info("Deleted existing 'courses' index");
            }
            
            createIndexIfNotExists();
            List<Course> courses = loadSampleData();
            indexCourses(courses);
            
            log.info("Re-indexing completed successfully. Indexed {} courses.", courses.size());
            
        } catch (Exception e) {
            log.error("Error during re-indexing: ", e);
            throw new RuntimeException("Failed to re-index data", e);
        }
    }
}
