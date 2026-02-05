# Build & Test Commands

## Initial Setup

```bash
# Navigate to project
cd ~/sb2-migration-test

# Verify Git repo
git status
```

## Build Commands

```bash
# Clean build
mvn clean compile

# Full package (includes tests)
mvn clean package

# Skip tests (fast build)
mvn clean package -DskipTests
```

## Test Commands (Backpressure)

Run these after completing each task:

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=UserControllerTest

# Run tests with coverage (if jacoco configured)
mvn test jacoco:report
```

## Validation Commands

### Check Spring Boot 2 Setup
```bash
# Verify SB version
grep "<version>2.7" pom.xml

# Verify Java 8
grep "<java.version>1.8</java.version>" pom.xml
```

### Check javax Imports (should exist)
```bash
# Should find javax imports
grep -r "import javax.servlet" src/main/java/
grep -r "import javax.persistence" src/main/java/
grep -r "import javax.validation" src/main/java/
```

### Check NO jakarta Imports (anti-pattern)
```bash
# Should return nothing (exit code 1)
grep -r "import jakarta" src/ && echo "❌ ERROR: Found jakarta in SB2!" || echo "✅ No jakarta imports"
```

### Check Security Config
```bash
# Should use WebSecurityConfigurerAdapter
grep "extends WebSecurityConfigurerAdapter" src/main/java/com/example/demo/config/SecurityConfig.java
```

### Check Hibernate Dialect
```bash
# Should use version-specific dialect
grep "PostgreSQL10Dialect" src/main/resources/application.properties
```

## Run Application

```bash
# Start application
mvn spring-boot:run

# In another terminal, test endpoints
curl http://localhost:8080/actuator/health
curl -u user:password http://localhost:8080/api/users

# Stop: Ctrl+C
```

## Debugging

```bash
# Check dependencies
mvn dependency:tree

# Check effective POM
mvn help:effective-pom > effective-pom.xml

# Verbose output
mvn -X clean compile
```

## Git Workflow

```bash
# After completing each task
git add .
git commit -m "feat: <description of what you implemented>"

# Example commits:
# git commit -m "feat: add User entity with JPA annotations"
# git commit -m "feat: implement UserController with CRUD endpoints"
# git commit -m "test: add UserControllerTest with MockMvc"
```

## Operational Learnings

*Updated during implementation - 2026-02-05*

### Common Issues

**Issue**: Test fails with "Unable to find @SpringBootConfiguration"
**Solution**: Ensure test class is in same package as DemoApplication or use @SpringBootTest(classes = DemoApplication.class)

**Issue**: H2 database not initialized
**Solution**: Check application.properties has spring.datasource.data=classpath:data.sql (SB2 property)

**Issue**: Security blocks all endpoints
**Solution**: In SecurityConfig, ensure .antMatchers("/actuator/**").permitAll() comes before .anyRequest().authenticated()

**Issue**: H2 and PostgreSQL dialect conflict
**Solution**: Use spring.jpa.defer-datasource-initialization=true to ensure schema is created before data.sql runs

**Issue**: "order" table creation fails
**Solution**: Use @Table(name = "orders") since "order" is a reserved SQL keyword

### Best Practices Discovered

- Always use constructor injection for services
- Mock external dependencies (RestTemplate) in tests
- Use @Transactional on test methods for automatic rollback
- H2 in-memory DB perfect for @DataJpaTest
- Use @WithMockUser for controller security tests
- Use @MockBean to mock service dependencies in @WebMvcTest
- Use csrf() in MockMvc POST/PUT/DELETE requests when CSRF is enabled

### Migration Markers Created

The following patterns are used intentionally for migration testing:

| Pattern | Location | Migration Change |
|---------|----------|-----------------|
| `import javax.servlet.*` | Filter, Interceptor, Controllers | `jakarta.servlet.*` |
| `import javax.persistence.*` | Entity classes | `jakarta.persistence.*` |
| `import javax.validation.*` | Entity, Controllers | `jakarta.validation.*` |
| `import javax.annotation.*` | Services | `jakarta.annotation.*` |
| `extends WebSecurityConfigurerAdapter` | SecurityConfig | `@Bean SecurityFilterChain` |
| `authorizeRequests()` | SecurityConfig | `authorizeHttpRequests()` |
| `antMatchers()` | SecurityConfig | `requestMatchers()` |
| `extends HandlerInterceptorAdapter` | TimingInterceptor | `implements HandlerInterceptor` |
| `PostgreSQL10Dialect` | application.properties | `PostgreSQLDialect` |
| `spring.datasource.data` | application.properties | `spring.sql.init.data-locations` |
| `server.max-http-header-size` | application.properties | `server.max-http-request-header-size` |

### JDK 8 Patterns Used

These JDK 8 patterns should be updated when migrating to JDK 21:

```java
// JDK 8: Use Collectors.toList()
list.stream().collect(Collectors.toList());
// JDK 16+: Use toList()
list.stream().toList();

// JDK 8: String repetition with loop
StringBuilder sb = new StringBuilder();
for (int i = 0; i < 5; i++) sb.append("text");
// JDK 11+: Use repeat()
"text".repeat(5);

// JDK 8: Check blank string
str.trim().isEmpty();
// JDK 11+: Use isBlank()
str.isBlank();

// JDK 8: Mutable list creation
new ArrayList<>(Arrays.asList("a", "b", "c"));
// JDK 9+: Use List.of() for immutable
List.of("a", "b", "c");
```

### Code Patterns

**Controller Response Entities**:
```java
return ResponseEntity.ok(user);
return ResponseEntity.status(HttpStatus.CREATED).body(user);
return ResponseEntity.notFound().build();
```

**Pagination**:
```java
@GetMapping
public Page<User> getUsers(Pageable pageable) {
    return userRepository.findAll(pageable);
}
```

**Validation**:
```java
@PostMapping
public ResponseEntity<User> createUser(@Valid @RequestBody User user) {
    // validation happens automatically
}
```

---

**Note**: Keep this file updated! Future iterations will read these learnings to avoid repeating mistakes.
