# Spring Boot 2 Migration Test Project

**Goal**: Create a Spring Boot 2.7 + JDK 8 Maven web project that comprehensively tests the migration toolkit by using all major features that differ between Spring Boot 2 and 3.

## Project Structure

```
sb2-migration-test/
├── pom.xml                          # Spring Boot 2.7.x + Java 8
├── src/main/java/com/example/demo/
│   ├── DemoApplication.java         # Main class
│   ├── config/
│   │   ├── SecurityConfig.java      # WebSecurityConfigurerAdapter (SB2)
│   │   ├── WebMvcConfig.java        # WebMvcConfigurer with interceptor registration
│   │   └── DataSourceConfig.java    # DataSource config (optional)
│   ├── controller/
│   │   ├── UserController.java      # REST endpoints (javax.servlet)
│   │   ├── OrderController.java     # Pagination, validation
│   │   └── StreamController.java    # JDK 8/21 feature showcase
│   ├── entity/
│   │   ├── User.java                # JPA entity (javax.persistence)
│   │   └── Order.java               # Relationships, validation
│   ├── repository/
│   │   ├── UserRepository.java      # Spring Data JPA
│   │   └── OrderRepository.java     # Custom queries
│   ├── service/
│   │   ├── UserService.java         # Business logic
│   │   └── OrderService.java        # RestTemplate usage
│   ├── interceptor/
│   │   └── TimingInterceptor.java   # extends HandlerInterceptorAdapter (SB2)
│   └── filter/
│       └── LoggingFilter.java       # javax.servlet.Filter
├── src/main/resources/
│   ├── application.properties       # SB2 property names
│   └── data.sql                     # Test data (spring.datasource.data)
└── src/test/java/
    ├── controller/
    │   ├── UserControllerTest.java  # @WebMvcTest
    │   └── StreamControllerTest.java
    ├── service/
    │   └── UserServiceTest.java     # @SpringBootTest with mocks
    └── repository/
        └── UserRepositoryTest.java  # @DataJpaTest
```

## Feature Coverage

### 1. javax.* → jakarta.* Namespace
- [x] **javax.servlet.Filter** - LoggingFilter
- [x] **javax.servlet.http** - HttpServletRequest/Response in controllers
- [x] **javax.persistence** - @Entity, @Id, @GeneratedValue, @OneToMany
- [x] **javax.validation** - @Valid, @NotNull, @Size, @Email
- [x] **javax.annotation** - @PostConstruct, @PreDestroy

### 2. Spring Security Changes
- [x] **WebSecurityConfigurerAdapter** - extends in SecurityConfig
- [x] **authorizeRequests()** - will need → authorizeHttpRequests()
- [x] **antMatchers()** - will need → requestMatchers()
- [x] **Basic Auth + In-Memory users**

### 2.1. Spring MVC Adapter Classes (Deprecated in SB3)
- [x] **HandlerInterceptorAdapter** - extends for custom interceptors
- [x] **WebMvcConfigurerAdapter** - extends for MVC configuration (already deprecated in SB2.7)
- [x] Will need direct implementation of HandlerInterceptor and WebMvcConfigurer interfaces

### 3. Hibernate Dialect
- [x] **PostgreSQL10Dialect** in application.properties
- [x] Will need generic PostgreSQLDialect in SB3

### 4. Configuration Properties
- [x] **server.max-http-header-size** (SB2) → server.max-http-request-header-size (SB3)
- [x] **spring.datasource.data** (SB2) → spring.sql.init.data-locations (SB3)
- [x] **spring.jpa.hibernate.use-new-id-generator-mappings** (removed in SB3)

### 5. JDK 8 vs 21 Features

**StreamController endpoints showcasing differences:**

- **GET /api/stream/optionals** 
  - JDK 8: Optional.orElse pattern
  - JDK 21: Optional.or(), Optional.stream()

- **GET /api/stream/collections**
  - JDK 8: Stream.collect patterns
  - JDK 21: Stream.toList() (Java 16+)

- **GET /api/stream/text**
  - JDK 8: String manipulation
  - JDK 21: String.repeat(), String.isBlank(), text blocks

### 6. Spring Data JPA
- [x] **CrudRepository** methods
- [x] **Custom queries** with @Query
- [x] **Pagination** - Pageable, Page<T>
- [x] **Relationships** - @OneToMany, @ManyToOne

### 7. REST Client
- [x] **RestTemplate** (legacy, prefer WebClient in SB3)
- [x] External API call in OrderService

### 8. Actuator
- [x] **Health endpoint** - /actuator/health
- [x] **Info endpoint** - /actuator/info

### 9. Testing
- [x] **@SpringBootTest** - Full integration test
- [x] **@WebMvcTest** - Controller tests with MockMvc
- [x] **@DataJpaTest** - Repository tests with H2
- [x] **Mockito** - Mock service layer

### 10. Dependency Injection
- [x] **Constructor injection** (recommended)
- [x] **@Autowired** on methods

## Endpoints

### User Management
- `POST /api/users` - Create user (validation with @Valid)
- `GET /api/users` - List users (pagination)
- `GET /api/users/{id}` - Get user by ID
- `PUT /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Delete user (secured)

### Order Management
- `POST /api/orders` - Create order
- `GET /api/orders` - List orders (pagination, filtering)
- `GET /api/orders/{id}` - Get order by ID

### Stream Features (JDK showcase)
- `GET /api/stream/optionals` - Optional API usage
- `GET /api/stream/collections` - Collection processing
- `GET /api/stream/text` - String features

### Actuator
- `GET /actuator/health`
- `GET /actuator/info`

## Dependencies (pom.xml)

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>2.7.18</version> <!-- Last SB2 version -->
</parent>

<properties>
    <java.version>1.8</java.version>
</properties>

<dependencies>
    <!-- Web -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <!-- Security -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    
    <!-- JPA -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    
    <!-- Validation -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    
    <!-- Actuator -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>
    
    <!-- H2 Database (test) -->
    <dependency>
        <groupId>com.h2database</groupId>
        <artifactId>h2</artifactId>
        <scope>runtime</scope>
    </dependency>
    
    <!-- PostgreSQL (for Dialect test) -->
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
        <scope>runtime</scope>
    </dependency>
    
    <!-- Test -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.springframework.security</groupId>
        <artifactId>spring-security-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

## Test Coverage

### Unit Tests (60-70% coverage target)
- Controller layer: MockMvc tests
- Service layer: Mockito mocks
- Repository layer: @DataJpaTest with H2

### Integration Tests
- Full Spring context
- Security integration
- Database integration

## Success Criteria

After running the migration toolkit:

1. ✅ All `javax.*` imports changed to `jakarta.*`
2. ✅ `WebSecurityConfigurerAdapter` refactored to SecurityFilterChain
3. ✅ `authorizeRequests()` → `authorizeHttpRequests()`
4. ✅ `antMatchers()` → `requestMatchers()`
5. ✅ Hibernate Dialect updated to generic
6. ✅ Configuration properties renamed
7. ✅ Java version updated to 21
8. ✅ All tests pass
9. ✅ Application starts successfully
10. ✅ All endpoints functional

## Additional Considerations

### Error Handling
- `@ControllerAdvice` for global exception handling
- Custom exceptions

### Logging
- SLF4J with Logback
- Logging Filter demonstration

### Documentation
- README with build/run instructions
- API documentation comments

## Migration Validation Script

Include a `validate.sh` script to verify migration:

```bash
#!/bin/bash
# Validate Spring Boot 3 migration

echo "=== Checking namespace migration ==="
grep -r "import javax\.servlet" src/ && echo "❌ Found javax.servlet" || echo "✅ No javax.servlet"
grep -r "import javax\.persistence" src/ && echo "❌ Found javax.persistence" || echo "✅ No javax.persistence"

echo "=== Checking Java version ==="
grep "<java.version>21</java.version>" pom.xml && echo "✅ Java 21" || echo "❌ Not Java 21"

echo "=== Checking Security config ==="
grep "WebSecurityConfigurerAdapter" src/ && echo "❌ Found old Security config" || echo "✅ Security config updated"

echo "=== Running tests ==="
mvn clean test

echo "=== Starting application ==="
timeout 30 mvn spring-boot:run &
sleep 20
curl -f http://localhost:8080/actuator/health && echo "✅ Application started" || echo "❌ Application failed"
kill %1
```
