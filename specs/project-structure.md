# Project Structure Specification

## Overview

Maven-based Spring Boot 2.7.18 + Java 8 web application.

## Directory Layout

```
sb2-migration-test/
├── pom.xml
├── README.md
├── validate.sh                          # Post-migration validation script
├── src/
│   ├── main/
│   │   ├── java/com/example/demo/
│   │   │   ├── DemoApplication.java     # @SpringBootApplication
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java  # extends WebSecurityConfigurerAdapter
│   │   │   │   ├── WebMvcConfig.java    # implements WebMvcConfigurer (register interceptors)
│   │   │   │   └── DataSourceConfig.java (optional)
│   │   │   ├── controller/
│   │   │   │   ├── UserController.java  # CRUD + validation
│   │   │   │   ├── OrderController.java # Pagination
│   │   │   │   └── StreamController.java # JDK feature showcase
│   │   │   ├── entity/
│   │   │   │   ├── User.java            # JPA entity
│   │   │   │   └── Order.java           # Related entity
│   │   │   ├── repository/
│   │   │   │   ├── UserRepository.java  # extends JpaRepository
│   │   │   │   └── OrderRepository.java # Custom queries
│   │   │   ├── service/
│   │   │   │   ├── UserService.java     # Business logic
│   │   │   │   └── OrderService.java    # RestTemplate usage
│   │   │   ├── interceptor/
│   │   │   │   └── TimingInterceptor.java # extends HandlerInterceptorAdapter (SB2)
│   │   │   ├── filter/
│   │   │   │   └── LoggingFilter.java   # javax.servlet.Filter
│   │   │   └── exception/
│   │   │       ├── GlobalExceptionHandler.java  # @ControllerAdvice
│   │   │       └── ResourceNotFoundException.java
│   │   └── resources/
│   │       ├── application.properties   # SB2 property names
│   │       └── data.sql                 # Test data (spring.datasource.data)
│   └── test/
│       └── java/com/example/demo/
│           ├── DemoApplicationTests.java
│           ├── controller/
│           │   ├── UserControllerTest.java  # @WebMvcTest
│           │   ├── OrderControllerTest.java
│           │   └── StreamControllerTest.java
│           ├── service/
│           │   ├── UserServiceTest.java     # @SpringBootTest with Mockito
│           │   └── OrderServiceTest.java
│           └── repository/
│               ├── UserRepositoryTest.java  # @DataJpaTest
│               └── OrderRepositoryTest.java
```

## Package Organization

### com.example.demo
- **DemoApplication** - Main entry point

### com.example.demo.config
- Security configuration
- WebMVC configuration (interceptor registration)
- Optional data source customization

### com.example.demo.interceptor
- Request/response interceptors
- Timing, logging, authentication checks

### com.example.demo.controller
- REST API endpoints
- Request/response handling
- Input validation

### com.example.demo.entity
- JPA entities
- Database mappings
- Relationships

### com.example.demo.repository
- Spring Data JPA interfaces
- Custom queries

### com.example.demo.service
- Business logic
- Transaction boundaries
- External service calls

### com.example.demo.filter
- Servlet filters
- Request/response logging

### com.example.demo.exception
- Global exception handling
- Custom exceptions

## Naming Conventions

### Classes
- Controllers: `*Controller.java`
- Entities: Domain name (e.g., `User.java`)
- Repositories: `*Repository.java`
- Services: `*Service.java`
- Tests: `*Test.java`

### Packages
- Lowercase, no underscores
- Group by layer (controller, service, etc.)

### REST Endpoints
- Base path: `/api`
- Resource paths: `/api/users`, `/api/orders`
- Use plural nouns
- HTTP methods: GET, POST, PUT, DELETE

## Configuration Files

### pom.xml
- Spring Boot 2.7.18 parent
- Java 1.8 source/target
- Dependencies: web, security, jpa, validation, actuator, h2, postgresql, test

### application.properties
- Spring Boot 2 property names
- H2 database configuration
- PostgreSQL Dialect (version-specific)
- Actuator endpoints exposure
- Logging levels

### data.sql
- Initial test data
- Users: admin, user
- Sample orders

## Build Output

```
target/
├── classes/                 # Compiled Java classes
├── test-classes/            # Compiled test classes
├── sb2-migration-test-0.0.1-SNAPSHOT.jar  # Executable JAR
└── surefire-reports/        # Test reports
```

## Constraints

1. **Java 8 only** - No Java 9+ features
2. **javax.* namespace** - No jakarta.* imports
3. **Spring Boot 2 patterns** - WebSecurityConfigurerAdapter, etc.
4. **Maven** - Not Gradle
5. **H2 in-memory** - For testing (runtime PostgreSQL for Dialect)
