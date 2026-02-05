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

*Update this section as you discover patterns, gotchas, or useful tips during development.*

### Common Issues

**Issue**: Test fails with "Unable to find @SpringBootConfiguration"
**Solution**: Ensure test class is in same package as DemoApplication or use @SpringBootTest(classes = DemoApplication.class)

**Issue**: H2 database not initialized
**Solution**: Check application.properties has spring.datasource.data=classpath:data.sql (SB2 property)

**Issue**: Security blocks all endpoints
**Solution**: In SecurityConfig, ensure .antMatchers("/actuator/**").permitAll() comes before .anyRequest().authenticated()

### Best Practices Discovered

- Always use constructor injection for services
- Mock external dependencies (RestTemplate) in tests
- Use @Transactional on test methods for automatic rollback
- H2 in-memory DB perfect for @DataJpaTest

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
