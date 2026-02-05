# Implementation Plan

**Project**: Spring Boot 2.7 + JDK 8 Migration Test Project  
**Goal**: Create comprehensive test project for migration toolkit validation  
**Status**: IMPLEMENTATION COMPLETE

---

## Implementation Summary

**All tasks completed successfully!**

### Files Created: 27 total
- 17 Main Java files
- 8 Test Java files  
- 2 Resource files (application.properties, data.sql)
- 1 pom.xml
- 1 validate.sh

### Verification Results
- [x] Spring Boot 2.7.18 configured
- [x] Java 1.8 configured
- [x] javax.servlet imports: 12 occurrences
- [x] javax.persistence imports: 19 occurrences
- [x] javax.validation imports: 9 occurrences
- [x] javax.annotation imports: 3 occurrences
- [x] NO jakarta imports found
- [x] WebSecurityConfigurerAdapter: used in SecurityConfig
- [x] HandlerInterceptorAdapter: used in TimingInterceptor
- [x] antMatchers(): used in SecurityConfig
- [x] authorizeRequests(): used in SecurityConfig
- [x] PostgreSQL10Dialect: configured in application.properties
- [x] spring.datasource.data: configured (SB2 property name)

STATUS: COMPLETE

---

## Overview

This project creates a Spring Boot 2.7.18 + Java 8 web application that exercises all major features differing between Spring Boot 2 and 3. The codebase will serve as a migration toolkit test target.

---

## Phase 1: Project Scaffold

### Task 1.1: Create Maven Project Structure
**Priority**: High  
**Dependencies**: None  
**Estimated Files**: 1

Create the base directory structure:
```
src/main/java/com/example/demo/
src/main/resources/
src/test/java/com/example/demo/
```

**Verification**:
```bash
ls -la src/main/java/com/example/demo/
```

---

### Task 1.2: Create pom.xml with Dependencies
**Priority**: High  
**Dependencies**: Task 1.1  
**Estimated Files**: 1

**Key Requirements**:
- Parent: `spring-boot-starter-parent:2.7.18`
- Java version: `1.8`
- Dependencies:
  - spring-boot-starter-web
  - spring-boot-starter-security
  - spring-boot-starter-data-jpa
  - spring-boot-starter-validation
  - spring-boot-starter-actuator
  - h2 (runtime)
  - postgresql (runtime, for dialect test)
  - spring-boot-starter-test (test)
  - spring-security-test (test)

**Verification**:
```bash
grep "<version>2.7" pom.xml
grep "<java.version>1.8</java.version>" pom.xml
mvn dependency:tree
```

---

### Task 1.3: Create application.properties
**Priority**: High  
**Dependencies**: Task 1.2  
**Estimated Files**: 1

**Key Properties (SB2 naming)**:
```properties
# Server
server.port=8080
server.max-http-header-size=8KB

# H2 Database
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.data=classpath:data.sql
spring.h2.console.enabled=true

# JPA
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.hibernate.use-new-id-generator-mappings=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQL10Dialect

# Actuator
management.endpoints.web.exposure.include=health,info

# Logging
logging.level.com.example.demo=DEBUG
```

**Verification**:
```bash
grep "PostgreSQL10Dialect" src/main/resources/application.properties
grep "spring.datasource.data" src/main/resources/application.properties
```

---

### Task 1.4: Create DemoApplication Main Class
**Priority**: High  
**Dependencies**: Task 1.2  
**Estimated Files**: 1

**File**: `src/main/java/com/example/demo/DemoApplication.java`

- `@SpringBootApplication` annotation
- Standard main method with `SpringApplication.run()`

**Verification**:
```bash
mvn clean compile
```

---

## Phase 2: Core Entities & Repositories

### Task 2.1: Create User Entity
**Priority**: High  
**Dependencies**: Task 1.4  
**Estimated Files**: 1

**File**: `src/main/java/com/example/demo/entity/User.java`

**Requirements**:
- Use `javax.persistence.*` imports (NOT jakarta)
- Annotations: `@Entity`, `@Table`, `@Id`, `@GeneratedValue`
- Fields:
  - `id` (Long, auto-generated)
  - `username` (@NotNull, @Size(min=3, max=50))
  - `email` (@NotNull, @Email)
  - `password` (@NotNull, @Size(min=6)) - @JsonProperty(access = WRITE_ONLY)
  - `fullName` (@NotNull)
  - `createdAt` (LocalDateTime)
- Use `javax.validation.constraints.*` imports
- @OneToMany relationship to Orders (optional, can be unidirectional from Order)

**Edge Cases**:
- Password should not be returned in responses
- createdAt should auto-populate with @PrePersist

---

### Task 2.2: Create Order Entity
**Priority**: High  
**Dependencies**: Task 2.1  
**Estimated Files**: 1

**File**: `src/main/java/com/example/demo/entity/Order.java`

**Requirements**:
- Use `javax.persistence.*` imports
- Annotations: `@Entity`, `@Table(name = "orders")` (order is reserved keyword)
- Fields:
  - `id` (Long, auto-generated)
  - `user` (@ManyToOne, @JoinColumn)
  - `productName` (@NotNull, @Size(max=255))
  - `quantity` (@Min(1))
  - `totalPrice` (@NotNull, @DecimalMin("0.01"))
  - `status` (Enum: PENDING, COMPLETED, CANCELLED)
  - `createdAt` (LocalDateTime)

**Design Decision**: Unidirectional relationship from Order -> User (simpler for testing)

---

### Task 2.3: Create OrderStatus Enum
**Priority**: Medium  
**Dependencies**: None  
**Estimated Files**: 1

**File**: `src/main/java/com/example/demo/entity/OrderStatus.java`

Values: `PENDING`, `COMPLETED`, `CANCELLED`

---

### Task 2.4: Create UserRepository
**Priority**: High  
**Dependencies**: Task 2.1  
**Estimated Files**: 1

**File**: `src/main/java/com/example/demo/repository/UserRepository.java`

- Extends `JpaRepository<User, Long>`
- Custom method: `Optional<User> findByUsername(String username)`
- Custom method: `Optional<User> findByEmail(String email)`

---

### Task 2.5: Create OrderRepository
**Priority**: High  
**Dependencies**: Task 2.2  
**Estimated Files**: 1

**File**: `src/main/java/com/example/demo/repository/OrderRepository.java`

- Extends `JpaRepository<Order, Long>`
- Custom query: `Page<Order> findByUserId(Long userId, Pageable pageable)`
- Custom query: `Page<Order> findByStatus(OrderStatus status, Pageable pageable)`
- @Query annotation for complex queries

---

### Task 2.6: Create data.sql Test Data
**Priority**: Medium  
**Dependencies**: Task 2.1, 2.2  
**Estimated Files**: 1

**File**: `src/main/resources/data.sql`

Insert test data:
- 2-3 users (admin, user, testuser)
- 5-6 orders with various statuses

---

## Phase 3: Exception Handling

### Task 3.1: Create ResourceNotFoundException
**Priority**: Medium  
**Dependencies**: Task 1.4  
**Estimated Files**: 1

**File**: `src/main/java/com/example/demo/exception/ResourceNotFoundException.java`

- Extends RuntimeException
- Constructor takes resource name and ID

---

### Task 3.2: Create GlobalExceptionHandler
**Priority**: Medium  
**Dependencies**: Task 3.1  
**Estimated Files**: 1

**File**: `src/main/java/com/example/demo/exception/GlobalExceptionHandler.java`

- `@ControllerAdvice` annotation
- Handle `ResourceNotFoundException` -> 404
- Handle `MethodArgumentNotValidException` -> 400 with field errors
- Handle generic Exception -> 500

---

## Phase 4: Services

### Task 4.1: Create UserService
**Priority**: High  
**Dependencies**: Task 2.4, 3.1  
**Estimated Files**: 1

**File**: `src/main/java/com/example/demo/service/UserService.java`

**Requirements**:
- Constructor injection (NOT @Autowired on fields)
- Use `javax.annotation.PostConstruct` for demo
- Methods:
  - `Page<User> findAll(Pageable pageable)`
  - `Optional<User> findById(Long id)` - Use Optional.orElse() pattern (JDK 8)
  - `User save(User user)`
  - `User update(Long id, User user)`
  - `void deleteById(Long id)`

**JDK 8 Patterns**:
```java
// Use this pattern (JDK 8)
return userRepository.findById(id)
    .orElseThrow(() -> new ResourceNotFoundException("User", id));

// NOT this (JDK 9+)
// return userRepository.findById(id).or(() -> ...);
```

---

### Task 4.2: Create OrderService
**Priority**: High  
**Dependencies**: Task 2.5, 4.1  
**Estimated Files**: 1

**File**: `src/main/java/com/example/demo/service/OrderService.java`

**Requirements**:
- Constructor injection
- Inject RestTemplate for external API demonstration
- Use `javax.annotation.PreDestroy` for demo
- Methods:
  - `Page<Order> findAll(Pageable pageable)`
  - `Page<Order> findByUserId(Long userId, Pageable pageable)`
  - `Page<Order> findByStatus(OrderStatus status, Pageable pageable)`
  - `Optional<Order> findById(Long id)`
  - `Order save(Order order)`
  - `void verifyExternalService()` - Uses RestTemplate

**JDK 8 Patterns**:
```java
// Use Collectors.toList() (JDK 8)
List<Order> orders = stream.collect(Collectors.toList());

// NOT stream().toList() (JDK 16+)
```

---

### Task 4.3: Create RestTemplate Bean
**Priority**: Medium  
**Dependencies**: Task 1.4  
**Estimated Files**: 1

Add `@Bean RestTemplate restTemplate()` in DemoApplication or a config class.

---

## Phase 5: Controllers

### Task 5.1: Create UserController
**Priority**: High  
**Dependencies**: Task 4.1  
**Estimated Files**: 1

**File**: `src/main/java/com/example/demo/controller/UserController.java`

**Endpoints**:
- `POST /api/users` - Create user with @Valid @RequestBody
- `GET /api/users` - List with Pageable
- `GET /api/users/{id}` - Get by ID
- `PUT /api/users/{id}` - Update
- `DELETE /api/users/{id}` - Delete (secured)

**Requirements**:
- Use `javax.servlet.http.HttpServletRequest` for request info
- Use `javax.validation.Valid` annotation
- ResponseEntity patterns from AGENTS.md

---

### Task 5.2: Create OrderController
**Priority**: High  
**Dependencies**: Task 4.2  
**Estimated Files**: 1

**File**: `src/main/java/com/example/demo/controller/OrderController.java`

**Endpoints**:
- `POST /api/orders` - Create order
- `GET /api/orders` - List with pagination and filtering (userId, status)
- `GET /api/orders/{id}` - Get by ID

**Pagination Example**:
```java
@GetMapping
public Page<Order> getOrders(
    @RequestParam(required = false) Long userId,
    @RequestParam(required = false) OrderStatus status,
    Pageable pageable) {
    // ...
}
```

---

### Task 5.3: Create StreamController
**Priority**: Medium  
**Dependencies**: Task 1.4  
**Estimated Files**: 1

**File**: `src/main/java/com/example/demo/controller/StreamController.java`

**Purpose**: Showcase JDK 8 patterns that differ from JDK 21

**Endpoints**:
- `GET /api/stream/optionals` - Optional API usage
- `GET /api/stream/collections` - Collection processing
- `GET /api/stream/text` - String features

**JDK 8 vs 21 Examples**:
```java
// Optionals endpoint
Map<String, Object> jdk8Patterns = new HashMap<>();
jdk8Patterns.put("orElse", optional.orElse("default"));
jdk8Patterns.put("isPresent", optional.isPresent());
// Note: Optional.or() is JDK 9+, Optional.stream() is JDK 9+

// Collections endpoint
List<Integer> numbers = IntStream.rangeClosed(1, size)
    .boxed()
    .collect(Collectors.toList()); // NOT .toList()

// Text endpoint
String repeated = "";
for (int i = 0; i < 5; i++) {
    repeated += "Ha-"; // String.repeat() is JDK 11+
}
```

---

## Phase 6: Security

### Task 6.1: Create SecurityConfig
**Priority**: High  
**Dependencies**: Task 5.1  
**Estimated Files**: 1

**File**: `src/main/java/com/example/demo/config/SecurityConfig.java`

**CRITICAL**: Must use Spring Boot 2 patterns:
- `extends WebSecurityConfigurerAdapter` (NOT SecurityFilterChain)
- `authorizeRequests()` (NOT authorizeHttpRequests())
- `antMatchers()` (NOT requestMatchers())

**Configuration**:
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {
    
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .authorizeRequests()
                .antMatchers("/actuator/**").permitAll()
                .antMatchers(HttpMethod.DELETE, "/api/users/**").hasRole("ADMIN")
                .antMatchers("/api/**").authenticated()
            .and()
            .httpBasic();
    }
    
    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.inMemoryAuthentication()
            .withUser("user").password(passwordEncoder().encode("password")).roles("USER")
            .and()
            .withUser("admin").password(passwordEncoder().encode("admin")).roles("ADMIN");
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

**Verification**:
```bash
grep "extends WebSecurityConfigurerAdapter" src/main/java/com/example/demo/config/SecurityConfig.java
grep "antMatchers" src/main/java/com/example/demo/config/SecurityConfig.java
grep "authorizeRequests" src/main/java/com/example/demo/config/SecurityConfig.java
```

---

## Phase 7: Interceptors & MVC Config

### Task 7.1: Create TimingInterceptor
**Priority**: Medium  
**Dependencies**: Task 1.4  
**Estimated Files**: 1

**File**: `src/main/java/com/example/demo/interceptor/TimingInterceptor.java`

**CRITICAL**: Must extend `HandlerInterceptorAdapter` (SB2 pattern)
- Use `javax.servlet.http.HttpServletRequest/Response`
- Override `preHandle()` and `afterCompletion()`
- Log request timing

**Verification**:
```bash
grep "extends HandlerInterceptorAdapter" src/main/java/com/example/demo/interceptor/TimingInterceptor.java
```

---

### Task 7.2: Create WebMvcConfig
**Priority**: Medium  
**Dependencies**: Task 7.1  
**Estimated Files**: 1

**File**: `src/main/java/com/example/demo/config/WebMvcConfig.java`

- `implements WebMvcConfigurer`
- Register TimingInterceptor for `/api/**`
- Exclude `/actuator/**`

---

## Phase 8: Filters

### Task 8.1: Create LoggingFilter
**Priority**: Medium  
**Dependencies**: Task 1.4  
**Estimated Files**: 1

**File**: `src/main/java/com/example/demo/filter/LoggingFilter.java`

**CRITICAL**: Must use `javax.servlet.Filter`
- Use `javax.servlet.FilterChain`
- Use `javax.servlet.http.HttpServletRequest/Response`
- Log incoming requests and response status

**Verification**:
```bash
grep "import javax.servlet" src/main/java/com/example/demo/filter/LoggingFilter.java
```

---

## Phase 9: Tests

### Task 9.1: Create DemoApplicationTests
**Priority**: High  
**Dependencies**: Phase 1-8 complete  
**Estimated Files**: 1

**File**: `src/test/java/com/example/demo/DemoApplicationTests.java`

- `@SpringBootTest` context load test
- Verify application starts

---

### Task 9.2: Create UserControllerTest
**Priority**: High  
**Dependencies**: Task 5.1  
**Estimated Files**: 1

**File**: `src/test/java/com/example/demo/controller/UserControllerTest.java`

- `@WebMvcTest(UserController.class)`
- Mock UserService with @MockBean
- MockMvc tests for all endpoints
- Test validation errors
- Test with @WithMockUser for security

**Test Cases**:
- Create user successfully (201)
- Create user with invalid data (400)
- Get user by ID (200)
- Get user not found (404)
- List users with pagination (200)
- Delete user as admin (204)
- Delete user without admin role (403)

---

### Task 9.3: Create OrderControllerTest
**Priority**: Medium  
**Dependencies**: Task 5.2  
**Estimated Files**: 1

**File**: `src/test/java/com/example/demo/controller/OrderControllerTest.java`

- Similar structure to UserControllerTest
- Test pagination parameters
- Test filtering by userId and status

---

### Task 9.4: Create StreamControllerTest
**Priority**: Low  
**Dependencies**: Task 5.3  
**Estimated Files**: 1

**File**: `src/test/java/com/example/demo/controller/StreamControllerTest.java`

- Test all three endpoints
- Verify response structure

---

### Task 9.5: Create UserServiceTest
**Priority**: Medium  
**Dependencies**: Task 4.1  
**Estimated Files**: 1

**File**: `src/test/java/com/example/demo/service/UserServiceTest.java`

- `@SpringBootTest` or `@ExtendWith(MockitoExtension.class)`
- Mock UserRepository
- Test business logic
- Verify exception handling

---

### Task 9.6: Create OrderServiceTest
**Priority**: Medium  
**Dependencies**: Task 4.2  
**Estimated Files**: 1

**File**: `src/test/java/com/example/demo/service/OrderServiceTest.java`

- Mock OrderRepository and RestTemplate
- Test filtering and pagination logic

---

### Task 9.7: Create UserRepositoryTest
**Priority**: Medium  
**Dependencies**: Task 2.4  
**Estimated Files**: 1

**File**: `src/test/java/com/example/demo/repository/UserRepositoryTest.java`

- `@DataJpaTest` - Uses H2 in-memory database
- Test custom query methods
- `@Transactional` for auto-rollback

---

### Task 9.8: Create OrderRepositoryTest
**Priority**: Low  
**Dependencies**: Task 2.5  
**Estimated Files**: 1

**File**: `src/test/java/com/example/demo/repository/OrderRepositoryTest.java`

- `@DataJpaTest`
- Test pagination queries
- Test status filtering

---

## Phase 10: Validation & Documentation

### Task 10.1: Run Full Test Suite
**Priority**: High  
**Dependencies**: All Phase 9 tasks  
**Estimated Time**: 5 min

```bash
mvn clean test
```

**Expected**: All tests pass

---

### Task 10.2: Verify Spring Boot 2 Patterns
**Priority**: High  
**Dependencies**: Task 10.1  
**Estimated Time**: 2 min

```bash
# Verify javax imports exist
grep -r "import javax.servlet" src/main/java/
grep -r "import javax.persistence" src/main/java/
grep -r "import javax.validation" src/main/java/

# Verify NO jakarta imports
grep -r "import jakarta" src/ && echo "FAIL" || echo "PASS"

# Verify SB2 Security patterns
grep "extends WebSecurityConfigurerAdapter" src/main/java/
grep "antMatchers" src/main/java/
grep "authorizeRequests" src/main/java/

# Verify SB2 Interceptor patterns
grep "extends HandlerInterceptorAdapter" src/main/java/

# Verify Hibernate dialect
grep "PostgreSQL10Dialect" src/main/resources/application.properties
```

---

### Task 10.3: Start Application & Test Endpoints
**Priority**: High  
**Dependencies**: Task 10.2  
**Estimated Time**: 5 min

```bash
# Start application
mvn spring-boot:run &

# Wait for startup
sleep 15

# Test endpoints
curl http://localhost:8080/actuator/health
curl -u user:password http://localhost:8080/api/users
curl -u user:password http://localhost:8080/api/stream/optionals

# Stop application
kill %1
```

---

### Task 10.4: Create validate.sh Script
**Priority**: Low  
**Dependencies**: Task 10.3  
**Estimated Files**: 1

Create validation script for post-migration testing (as specified in features.md).

---

## Risk Assessment

### High Risk

1. **Security Configuration Complexity**
   - WebSecurityConfigurerAdapter has multiple override methods
   - Easy to misconfigure authorization rules
   - Mitigation: Test security with @WithMockUser

2. **JPA Relationship Mapping**
   - @OneToMany/@ManyToOne can cause serialization issues
   - Mitigation: Use @JsonIgnore or DTOs

### Medium Risk

3. **Test Context Loading**
   - @WebMvcTest may not load all necessary beans
   - Mitigation: Use @MockBean for dependencies

4. **H2 Compatibility**
   - H2 syntax differs from PostgreSQL
   - Mitigation: Use standard SQL in data.sql

### Low Risk

5. **Pagination Testing**
   - PageRequest API is stable
   - Well-documented

---

## Open Questions (Resolved)

1. **Should User and Order have bidirectional relationship?**
   - **Decision**: No, use unidirectional (Order -> User) for simplicity

2. **What validation rules for User entity?**
   - **Decision**: As specified in API_SPEC.md

3. **Should OrderService make real HTTP calls?**
   - **Decision**: Use RestTemplate bean, mock in tests

---

## Task Summary

| Phase | Tasks | Priority | Est. Time |
|-------|-------|----------|-----------|
| 1. Scaffold | 4 | High | 15 min |
| 2. Entities | 6 | High | 30 min |
| 3. Exceptions | 2 | Medium | 10 min |
| 4. Services | 3 | High | 25 min |
| 5. Controllers | 3 | High | 30 min |
| 6. Security | 1 | High | 15 min |
| 7. Interceptors | 2 | Medium | 10 min |
| 8. Filters | 1 | Medium | 10 min |
| 9. Tests | 8 | High | 60 min |
| 10. Validation | 4 | High | 15 min |

**Total Estimated Time**: ~3.5 hours
**Total Files**: ~30 files

---

## Execution Order

1. Tasks 1.1 -> 1.2 -> 1.3 -> 1.4 (sequential, dependencies)
2. Tasks 2.1 -> 2.2 + 2.3 (parallel after 2.1)
3. Tasks 2.4, 2.5 (parallel after respective entities)
4. Task 2.6 (after entities)
5. Tasks 3.1 -> 3.2 (sequential)
6. Tasks 4.1 -> 4.2 (sequential, 4.2 depends on 4.1)
7. Task 4.3 (can be parallel with 4.1)
8. Tasks 5.1, 5.2, 5.3 (parallel after services)
9. Task 6.1 (after controllers)
10. Tasks 7.1 -> 7.2 (sequential)
11. Task 8.1 (independent)
12. Tasks 9.1-9.8 (mostly parallel)
13. Tasks 10.1 -> 10.2 -> 10.3 -> 10.4 (sequential)

---

## Constraints Checklist

Before marking any task complete, verify:

- [ ] All imports use `javax.*` NOT `jakarta.*`
- [ ] Java 8 compatible syntax (no var, no text blocks, no stream().toList())
- [ ] Spring Boot 2 patterns used (WebSecurityConfigurerAdapter, etc.)
- [ ] Constructor injection preferred
- [ ] `mvn clean compile` succeeds

---

---

## Key Migration Markers Reference

These patterns are **intentionally** used to enable migration testing:

| Category | SB2 Pattern | SB3 Migration |
|----------|-------------|---------------|
| **Namespace** | `import javax.servlet.*` | `import jakarta.servlet.*` |
| **Namespace** | `import javax.persistence.*` | `import jakarta.persistence.*` |
| **Namespace** | `import javax.validation.*` | `import jakarta.validation.*` |
| **Security** | `extends WebSecurityConfigurerAdapter` | `@Bean SecurityFilterChain` |
| **Security** | `authorizeRequests()` | `authorizeHttpRequests()` |
| **Security** | `antMatchers()` | `requestMatchers()` |
| **MVC** | `extends HandlerInterceptorAdapter` | `implements HandlerInterceptor` |
| **Hibernate** | `PostgreSQL10Dialect` | `PostgreSQLDialect` |
| **Properties** | `server.max-http-header-size` | `server.max-http-request-header-size` |
| **Properties** | `spring.datasource.data` | `spring.sql.init.data-locations` |
| **Properties** | `spring.datasource.initialization-mode` | `spring.sql.init.mode` |
| **JDK** | `Stream.collect(Collectors.toList())` | `Stream.toList()` |
| **JDK** | Manual String loops | `String.repeat()`, `String.isBlank()` |

---

## Task Dependency Graph (Visual)

```
Phase 1: Scaffold
┌────────────────────────────────────────────────────────┐
│  Task 1.1 (Dirs) ──> Task 1.2 (pom.xml) ──────────┐   │
│                           │                        │   │
│                           v                        │   │
│                      Task 1.3 (props)              │   │
│                           │                        │   │
│                           v                        v   │
│                      Task 1.4 (DemoApp) <──────────┘   │
└────────────────────────────────────────────────────────┘
                            │
                            v
Phase 2: Entities & Repositories
┌────────────────────────────────────────────────────────┐
│                      Task 2.1 (User)                   │
│                     /            \                     │
│                    v              v                    │
│           Task 2.2 (Order)    Task 2.4 (UserRepo)     │
│              |                    |                    │
│              v                    v                    │
│           Task 2.3 (Enum)     Task 2.5 (OrderRepo)    │
│              |                    |                    │
│              └────────┬───────────┘                    │
│                       v                                │
│                   Task 2.6 (data.sql)                  │
└────────────────────────────────────────────────────────┘
                            │
                            v
Phase 3: Exceptions
┌────────────────────────────────────────────────────────┐
│  Task 3.1 (ResourceNotFound) ──> Task 3.2 (Handler)   │
└────────────────────────────────────────────────────────┘
                            │
                            v
Phase 4: Services
┌────────────────────────────────────────────────────────┐
│  Task 4.3 (RestTemplate)                               │
│        │                                               │
│        v                                               │
│  Task 4.1 (UserService) ──> Task 4.2 (OrderService)   │
└────────────────────────────────────────────────────────┘
                            │
                            v
Phase 5: Controllers
┌────────────────────────────────────────────────────────┐
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐    │
│  │ Task 5.1    │  │ Task 5.2    │  │ Task 5.3    │    │
│  │ UserCtrl    │  │ OrderCtrl   │  │ StreamCtrl  │    │
│  └─────────────┘  └─────────────┘  └─────────────┘    │
│          │               │               │             │
│          └───────────────┴───────────────┘             │
└────────────────────────────────────────────────────────┘
                            │
                            v
Phase 6-8: Security, Interceptors, Filters
┌────────────────────────────────────────────────────────┐
│  Task 6.1 (Security) ──> Task 7.1 (Interceptor) ──>   │
│                          Task 7.2 (MvcConfig)   ──>   │
│                          Task 8.1 (Filter)            │
└────────────────────────────────────────────────────────┘
                            │
                            v
Phase 9: Testing
┌────────────────────────────────────────────────────────┐
│  ┌────────────────┐ ┌────────────────┐ ┌────────────┐ │
│  │ Task 9.1       │ │ Task 9.5       │ │ Task 9.7   │ │
│  │ AppTests       │ │ UserSvcTest    │ │ UserRepo   │ │
│  └────────────────┘ └────────────────┘ │ Test       │ │
│  ┌────────────────┐ ┌────────────────┐ └────────────┘ │
│  │ Task 9.2       │ │ Task 9.6       │ ┌────────────┐ │
│  │ UserCtrlTest   │ │ OrderSvcTest   │ │ Task 9.8   │ │
│  └────────────────┘ └────────────────┘ │ OrderRepo  │ │
│  ┌────────────────┐                    │ Test       │ │
│  │ Task 9.3       │                    └────────────┘ │
│  │ OrderCtrlTest  │                                   │
│  └────────────────┘                                   │
│  ┌────────────────┐                                   │
│  │ Task 9.4       │                                   │
│  │ StreamCtrlTest │                                   │
│  └────────────────┘                                   │
└────────────────────────────────────────────────────────┘
                            │
                            v
Phase 10: Validation
┌────────────────────────────────────────────────────────┐
│  Task 10.1 (Tests) ──> Task 10.2 (Verify) ──>         │
│  Task 10.3 (Run App) ──> Task 10.4 (validate.sh)      │
└────────────────────────────────────────────────────────┘
```

---

