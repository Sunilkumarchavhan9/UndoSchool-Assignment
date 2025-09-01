# Course Search Application

A Spring Boot application with Elasticsearch integration for searching and filtering educational courses. This application provides a comprehensive search API with advanced features including autocomplete, fuzzy search, and complex filtering capabilities.

## 🚀 Features

### Core Features (Assignment A)
- **Full-text search** in course titles and descriptions
- **Advanced filtering** by category, type, age range, price range, and session dates
- **Multiple sorting options** (upcoming sessions, price ascending/descending)
- **Pagination** support for large result sets
- **RESTful API** with comprehensive endpoints

### Bonus Features (Assignment B)
- **Autocomplete suggestions** for course titles
- **Fuzzy search** with typo tolerance
- **Weighted search** (title has higher relevance than description)

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- Docker and Docker Compose
- Git

## 🛠️ Setup Instructions

### 1. Clone the Repository

```bash
git clone <repository-url>
cd course-search
```

### 2. Start Elasticsearch

```bash
docker-compose up -d
```

This will start Elasticsearch on `localhost:9200` with the following configuration:
- Single-node cluster
- No authentication required
- 512MB heap size
- Data persistence enabled

### 3. Verify Elasticsearch is Running

```bash
curl http://localhost:9200
```

You should see a response similar to:
```json
{
  "name" : "elasticsearch",
  "cluster_name" : "docker-cluster",
  "cluster_uuid" : "...",
  "version" : {
    "number" : "8.11.0",
    "build_flavor" : "default",
    "build_type" : "docker",
    "build_hash" : "...",
    "build_date" : "2024-01-01T00:00:00.000Z",
    "build_snapshot" : false,
    "lucene_version" : "...",
    "minimum_wire_compatibility_version" : "7.17.0",
    "minimum_index_compatibility_version" : "7.0.0"
  },
  "tagline" : "You Know, for Search"
}
```

### 4. Build and Run the Application

```bash
mvn clean install
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 5. Verify Data Indexing

The application automatically indexes sample data on startup. You can verify this by checking the logs for messages like:
```
INFO - Data indexing completed successfully. Indexed 50 courses.
```

## 📊 Sample Data

The application includes 50 sample courses with diverse categories:
- **Math**: Advanced Mathematics, Chess Strategy, Creative Problem Solving
- **Science**: Physics, Chemistry, Environmental Science, Astronomy
- **Art**: Creative Art, Digital Art, Photography, Pottery
- **Music**: Music Theory, Piano, Guitar, Drum Circle
- **Sports**: Soccer, Basketball, Tennis, Swimming, Martial Arts
- **Technology**: Coding, Robotics, 3D Printing, Web Development
- **Language**: Spanish, French, Japanese
- **Literature**: Creative Writing, Poetry, Mythology
- **History**: Ancient History, World Geography, Archaeology
- **Cooking**: Cooking Basics, World Cuisine
- **Dance**: Ballet, Jazz, Hip Hop
- **Theater**: Performance, Magic

## 🔍 API Endpoints

### Main Search Endpoint

**GET** `/api/search`

Search courses with multiple filters and sorting options.

**Query Parameters:**
- `q` (optional): Search keyword for title and description
- `minAge` (optional): Minimum age filter
- `maxAge` (optional): Maximum age filter
- `category` (optional): Category filter (exact match)
- `type` (optional): Course type filter (ONE_TIME, COURSE, CLUB)
- `minPrice` (optional): Minimum price filter
- `maxPrice` (optional): Maximum price filter
- `startDate` (optional): ISO-8601 date for upcoming sessions
- `sort` (optional): Sort option (upcoming, priceAsc, priceDesc)
- `page` (optional): Page number (default: 0)
- `size` (optional): Page size (default: 10, max: 100)

**Example Requests:**

```bash
# Basic search
curl "http://localhost:8080/api/search?q=math"

# Search with filters
curl "http://localhost:8080/api/search?q=programming&category=Technology&minPrice=100&maxPrice=300&sort=priceAsc"

# Search by age range
curl "http://localhost:8080/api/search?minAge=10&maxAge=15&type=COURSE"

# Search upcoming sessions
curl "http://localhost:8080/api/search?startDate=2025-01-20T00:00:00Z&sort=upcoming"
```

**Response Format:**
```json
{
  "total": 15,
  "courses": [
    {
      "id": "1",
      "title": "Advanced Mathematics",
      "description": "Comprehensive mathematics course...",
      "category": "Math",
      "type": "COURSE",
      "gradeRange": "9th-12th",
      "minAge": 14,
      "maxAge": 18,
      "price": 299.99,
      "nextSessionDate": "2025-01-15T09:00:00Z"
    }
  ],
  "page": 0,
  "size": 10
}
```

### Autocomplete Endpoint (Bonus)

**GET** `/api/search/suggest`

Get autocomplete suggestions for course titles.

**Query Parameters:**
- `q` (required): Partial title query
- `size` (optional): Number of suggestions (default: 10, max: 50)

**Example:**
```bash
curl "http://localhost:8080/api/search/suggest?q=math&size=5"
```

**Response:**
```json
[
  "Advanced Mathematics",
  "Creative Problem Solving",
  "Chess Strategy Club"
]
```

### Fuzzy Search Endpoint (Bonus)

**GET** `/api/search/fuzzy`

Search with typo tolerance and fuzzy matching.

**Query Parameters:**
- `q` (required): Search query with potential typos
- `page` (optional): Page number (default: 0)
- `size` (optional): Page size (default: 10)

**Example:**
```bash
curl "http://localhost:8080/api/search/fuzzy?q=mathematcs&page=0&size=10"
```

### Utility Endpoints

**GET** `/api/health`
- Health check endpoint

**GET** `/api/categories`
- Get available course categories

**GET** `/api/types`
- Get available course types

**POST** `/api/admin/reindex`
- Manually re-index all data (for testing)

## 🧪 Testing

### Run Integration Tests

```bash
mvn test
```

The integration tests use Testcontainers to spin up an ephemeral Elasticsearch instance and test all functionality including:
- Search by title, category, price range, age range
- Sorting by price and date
- Pagination
- Fuzzy search with typos
- Autocomplete suggestions
- Complex multi-filter searches

### Manual Testing Examples

```bash
# Test basic search
curl "http://localhost:8080/api/search?q=science"

# Test price filtering
curl "http://localhost:8080/api/search?minPrice=100&maxPrice=200"

# Test age filtering
curl "http://localhost:8080/api/search?minAge=10&maxAge=15"

# Test category filtering
curl "http://localhost:8080/api/search?category=Art"

# Test type filtering
curl "http://localhost:8080/api/search?type=COURSE"

# Test sorting
curl "http://localhost:8080/api/search?sort=priceAsc"

# Test pagination
curl "http://localhost:8080/api/search?page=1&size=5"

# Test autocomplete
curl "http://localhost:8080/api/search/suggest?q=prog"

# Test fuzzy search
curl "http://localhost:8080/api/search/fuzzy?q=mathematcs"
```

## 🏗️ Architecture

### Project Structure

```
src/
├── main/
│   ├── java/com/undooschool/coursesearch/
│   │   ├── CourseSearchApplication.java          # Main application class
│   │   ├── config/
│   │   │   └── ElasticsearchConfig.java         # Elasticsearch configuration
│   │   ├── controller/
│   │   │   └── CourseSearchController.java      # REST endpoints
│   │   ├── document/
│   │   │   └── Course.java                      # Elasticsearch document
│   │   ├── dto/
│   │   │   ├── SearchRequestDto.java            # Search request DTO
│   │   │   └── SearchResponseDto.java           # Search response DTO
│   │   ├── repository/
│   │   │   └── CourseRepository.java            # Elasticsearch repository
│   │   └── service/
│   │       ├── CourseSearchService.java         # Search business logic
│   │       └── DataIndexingService.java         # Data indexing service
│   └── resources/
│       ├── application.yml                      # Application configuration
│       └── sample-courses.json                  # Sample data (50 courses)
└── test/
    └── java/com/undooschool/coursesearch/
        └── integration/
            └── CourseSearchIntegrationTest.java # Integration tests
```

### Key Components

1. **Course Document**: Elasticsearch entity with proper field mappings
2. **CourseRepository**: Spring Data Elasticsearch repository with custom queries
3. **CourseSearchService**: Business logic for complex search operations
4. **DataIndexingService**: Handles data loading and indexing on startup
5. **CourseSearchController**: REST API endpoints with comprehensive error handling

### Elasticsearch Configuration

- **Index**: `courses`
- **Field Mappings**:
  - `title`, `description`: Text fields with standard analyzer
  - `category`, `type`, `gradeRange`: Keyword fields for exact matching
  - `minAge`, `maxAge`: Integer fields for range queries
  - `price`: Double field for numeric range queries
  - `nextSessionDate`: Date field with ISO-8601 format
  - `titleSuggest`: Completion field for autocomplete

## 🔧 Configuration

### Application Properties

```yaml
server:
  port: 8080

spring:
  application:
    name: course-search
  elasticsearch:
    uris: http://localhost:9200
    connection-timeout: 30s
    socket-timeout: 30s

logging:
  level:
    com.undooschool.coursesearch: DEBUG
    org.springframework.data.elasticsearch: DEBUG
    org.elasticsearch: INFO
```

### Docker Compose

```yaml
version: '3.8'

services:
  elasticsearch:
    image: docker.elastic.co/elasticsearch/elasticsearch:8.11.0
    container_name: elasticsearch
    environment:
      - discovery.type=single-node
      - xpack.security.enabled=false
      - "ES_JAVA_OPTS=-Xms512m -Xmx512m"
    ulimits:
      memlock:
        soft: -1
        hard: -1
    volumes:
      - elasticsearch-data:/usr/share/elasticsearch/data
    ports:
      - "9200:9200"
      - "9300:9300"
    networks:
      - elastic

volumes:
  elasticsearch-data:
    driver: local

networks:
  elastic:
    driver: bridge
```

## 🚀 Deployment

### Local Development

1. Start Elasticsearch: `docker-compose up -d`
2. Run application: `mvn spring-boot:run`
3. Access API: `http://localhost:8080/api/health`

### Production Considerations

- Configure Elasticsearch cluster for high availability
- Set up proper security (authentication/authorization)
- Configure logging levels for production
- Set up monitoring and health checks
- Consider using environment-specific configurations

## 📝 API Documentation

### Search Parameters

| Parameter | Type | Description | Example |
|-----------|------|-------------|---------|
| `q` | String | Search keyword | `"math"` |
| `minAge` | Integer | Minimum age | `10` |
| `maxAge` | Integer | Maximum age | `15` |
| `category` | String | Category filter | `"Science"` |
| `type` | String | Course type | `"COURSE"` |
| `minPrice` | Double | Minimum price | `100.0` |
| `maxPrice` | Double | Maximum price | `300.0` |
| `startDate` | DateTime | Start date (ISO-8601) | `"2025-01-20T00:00:00Z"` |
| `sort` | String | Sort option | `"priceAsc"` |
| `page` | Integer | Page number | `0` |
| `size` | Integer | Page size | `10` |

### Sort Options

- `upcoming` (default): Sort by nextSessionDate ascending
- `priceAsc`: Sort by price ascending (low to high)
- `priceDesc`: Sort by price descending (high to low)

### Course Types

- `ONE_TIME`: Single session courses
- `COURSE`: Multi-session courses
- `CLUB`: Ongoing club activities

## 🐛 Troubleshooting

### Common Issues

1. **Elasticsearch Connection Failed**
   - Ensure Docker is running
   - Check if Elasticsearch container is healthy: `docker ps`
   - Verify port 9200 is not blocked

2. **Data Not Indexed**
   - Check application logs for indexing errors
   - Verify `sample-courses.json` exists in `src/main/resources`
   - Use `/api/admin/reindex` endpoint to manually re-index

3. **Search Returns No Results**
   - Verify data is indexed: check application logs
   - Try broader search terms
   - Check if filters are too restrictive

4. **Port Already in Use**
   - Change port in `application.yml`
   - Or stop the process using port 8080

### Logs

Enable debug logging to see detailed Elasticsearch queries:
```yaml
logging:
  level:
    com.undooschool.coursesearch: DEBUG
    org.springframework.data.elasticsearch: DEBUG
```

## 📄 License

This project is created for educational purposes as part of the UndooSchool assignment.

## 🤝 Contributing

This is an assignment project. For questions or issues, please contact the course instructor.

---

**Note**: This application is designed for educational purposes and includes comprehensive search functionality with Elasticsearch integration, autocomplete features, and fuzzy search capabilities as specified in the assignment requirements.
