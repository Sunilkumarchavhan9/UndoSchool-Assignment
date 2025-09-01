package com.undooschool.coursesearch.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.MultiMatchQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.RangeQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.TermQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.json.JsonData;
import com.undooschool.coursesearch.document.Course;
import com.undooschool.coursesearch.dto.SearchRequestDto;
import com.undooschool.coursesearch.dto.SearchResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CourseSearchService {

    private final ElasticsearchClient elasticsearchClient;
    private static final String INDEX_NAME = "courses";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'");


    public SearchResponseDto searchCourses(SearchRequestDto searchRequest) {
        try {
            log.info("Searching courses with request: {}", searchRequest);

            Query query = buildSearchQuery(searchRequest);
            List<co.elastic.clients.elasticsearch._types.SortOptions> sortOptions = buildSortOptions(searchRequest.getSort());
            SearchRequest.Builder searchRequestBuilder = new SearchRequest.Builder()
                    .index(INDEX_NAME)
                    .query(query)
                    .from(searchRequest.getPage() * searchRequest.getSize())
                    .size(searchRequest.getSize())
                    .sort(sortOptions);

            SearchRequest esSearchRequest = searchRequestBuilder.build();
            SearchResponse<Course> response = elasticsearchClient.search(esSearchRequest, Course.class);
            List<Course> courses = response.hits().hits().stream()
                    .map(Hit::source)
                    .collect(Collectors.toList());

            long totalHits = response.hits().total().value();

            log.info("Found {} courses out of {} total hits", courses.size(), totalHits);

            return SearchResponseDto.builder()
                    .total(totalHits)
                    .courses(courses)
                    .page(searchRequest.getPage())
                    .size(searchRequest.getSize())
                    .build();

        } catch (Exception e) {
            log.error("Error searching courses: ", e);
            throw new RuntimeException("Failed to search courses", e);
        }
    }


    private Query buildSearchQuery(SearchRequestDto searchRequest) {
        BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();

        if (searchRequest.getQuery() != null && !searchRequest.getQuery().trim().isEmpty()) {
            MultiMatchQuery multiMatchQuery = MultiMatchQuery.of(m -> m
                    .query(searchRequest.getQuery())
                    .fields("title^2", "description")
                    .fuzziness("AUTO")
            );
            boolQueryBuilder.must(multiMatchQuery._toQuery());
        }
        if (searchRequest.getMinAge() != null || searchRequest.getMaxAge() != null) {
            RangeQuery.Builder ageRangeBuilder = new RangeQuery.Builder().field("minAge");
            if (searchRequest.getMaxAge() != null) {
                ageRangeBuilder.lte(JsonData.of(searchRequest.getMaxAge()));
            }
            if (searchRequest.getMinAge() != null) {
                ageRangeBuilder.gte(JsonData.of(searchRequest.getMinAge()));
            }
            boolQueryBuilder.filter(ageRangeBuilder.build()._toQuery());
        }

        if (searchRequest.getMinPrice() != null || searchRequest.getMaxPrice() != null) {
            RangeQuery.Builder priceRangeBuilder = new RangeQuery.Builder().field("price");
            if (searchRequest.getMinPrice() != null) {
                priceRangeBuilder.gte(JsonData.of(searchRequest.getMinPrice()));
            }
            if (searchRequest.getMaxPrice() != null) {
                priceRangeBuilder.lte(JsonData.of(searchRequest.getMaxPrice()));
            }
            boolQueryBuilder.filter(priceRangeBuilder.build()._toQuery());
        }

        if (searchRequest.getCategory() != null && !searchRequest.getCategory().trim().isEmpty()) {
            TermQuery categoryQuery = TermQuery.of(t -> t
                    .field("category")
                    .value(searchRequest.getCategory())
            );
            boolQueryBuilder.filter(categoryQuery._toQuery());
        }

        if (searchRequest.getType() != null && !searchRequest.getType().trim().isEmpty()) {
            TermQuery typeQuery = TermQuery.of(t -> t
                    .field("type")
                    .value(searchRequest.getType())
            );
            boolQueryBuilder.filter(typeQuery._toQuery());
        }

        if (searchRequest.getStartDate() != null) {
            RangeQuery dateQuery = RangeQuery.of(r -> r
                    .field("nextSessionDate")
                    .gte(JsonData.of(searchRequest.getStartDate().format(DATE_FORMATTER)))
            );
            boolQueryBuilder.filter(dateQuery._toQuery());
        }

        return boolQueryBuilder.build()._toQuery();
    }

   
    private List<co.elastic.clients.elasticsearch._types.SortOptions> buildSortOptions(String sort) {
        List<co.elastic.clients.elasticsearch._types.SortOptions> sortOptions = new ArrayList<>();

        if (sort == null || sort.trim().isEmpty() || "upcoming".equals(sort)) {
            sortOptions.add(co.elastic.clients.elasticsearch._types.SortOptions.of(s -> s
                    .field(f -> f
                            .field("nextSessionDate")
                            .order(SortOrder.Asc)
                    )
            ));
        } else if ("priceAsc".equals(sort)) {
            sortOptions.add(co.elastic.clients.elasticsearch._types.SortOptions.of(s -> s
                    .field(f -> f
                            .field("price")
                            .order(SortOrder.Asc)
                    )
            ));
        } else if ("priceDesc".equals(sort)) {
            sortOptions.add(co.elastic.clients.elasticsearch._types.SortOptions.of(s -> s
                    .field(f -> f
                            .field("price")
                            .order(SortOrder.Desc)
                    )
            ));
        } else {
            sortOptions.add(co.elastic.clients.elasticsearch._types.SortOptions.of(s -> s
                    .field(f -> f
                            .field("nextSessionDate")
                            .order(SortOrder.Asc)
                    )
            ));
        }

        return sortOptions;
    }


    public List<String> getAutocompleteSuggestions(String query, int size) {
        try {
            log.info("Getting autocomplete suggestions for query: {}", query);

            if (query == null || query.trim().isEmpty()) {
                return new ArrayList<>();
            }


            SearchRequest searchRequest = SearchRequest.of(s -> s
                    .index(INDEX_NAME)
                    .query(q -> q
                            .prefix(p -> p
                                    .field("title")
                                    .value(query)
                            )
                    )
                    .size(size)
                    .sort(sort -> sort
                            .field(f -> f.field("_score").order(SortOrder.Desc))
                    )
                    .source(src -> src
                            .filter(f -> f
                                    .includes("title")
                            )
                    )
            );

            SearchResponse<Course> response = elasticsearchClient.search(searchRequest, Course.class);

            return response.hits().hits().stream()
                    .map(Hit::source)
                    .filter(doc -> doc != null && doc.getTitle() != null)
                    .map(Course::getTitle)
                    .distinct()
                    .limit(size)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Error getting autocomplete suggestions: ", e);
            return new ArrayList<>();
        }
    }


    public SearchResponseDto fuzzySearch(String query, int page, int size) {
        try {
            log.info("Performing fuzzy search for query: {}", query);

            if (query == null || query.trim().isEmpty()) {
                return SearchResponseDto.builder()
                        .total(0)
                        .courses(new ArrayList<>())
                        .page(page)
                        .size(size)
                        .build();
            }

            MultiMatchQuery fuzzyQuery = MultiMatchQuery.of(m -> m
                    .query(query)
                    .fields("title^3", "description^1")
                    .fuzziness("AUTO")
                    .prefixLength(1)
                    .maxExpansions(50)
            );

            SearchRequest searchRequest = SearchRequest.of(s -> s
                    .index(INDEX_NAME)
                    .query(fuzzyQuery._toQuery())
                    .from(page * size)
                    .size(size)
                    .sort(sort -> sort
                            .field(f -> f
                                    .field("_score")
                                    .order(SortOrder.Desc)
                            )
                    )
            );

            SearchResponse<Course> response = elasticsearchClient.search(searchRequest, Course.class);

            List<Course> courses = response.hits().hits().stream()
                    .map(Hit::source)
                    .collect(Collectors.toList());

            long totalHits = response.hits().total().value();

            return SearchResponseDto.builder()
                    .total(totalHits)
                    .courses(courses)
                    .page(page)
                    .size(size)
                    .build();

        } catch (Exception e) {
            log.error("Error performing fuzzy search: ", e);
            throw new RuntimeException("Failed to perform fuzzy search", e);
        }
    }
}
