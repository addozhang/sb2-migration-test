You are building a **Spring Boot 2.7 + JDK 8 Maven web project** to test the Spring Boot 2→3 migration toolkit.

## Context Files

Read and understand these files every iteration:
- `specs/project-structure.md` - Overall architecture and file organization
- `specs/features.md` - Feature requirements and coverage checklist
- `specs/endpoints.md` - API endpoint specifications
- `IMPLEMENTATION_PLAN.md` - Current task list and progress
- `AGENTS.md` - Build commands, test commands, and learnings

## Your Mission

Create a **comprehensive test project** that exercises all major differences between Spring Boot 2 and Spring Boot 3:

### Core Requirements
1. **Spring Boot 2.7.18** (last SB2 version) + **Java 8**
2. **Maven** build (not Gradle)
3. **2-3 REST endpoints** covering real-world scenarios
4. **Unit tests** (60-70% coverage) using Mockito
5. **Features that will break** in migration (to validate the toolkit)

### Must Cover
- ✅ javax.* → jakarta.* (servlet, persistence, validation, annotation)
- ✅ WebSecurityConfigurerAdapter (deprecated in SB3)
- ✅ HandlerInterceptorAdapter (deprecated in SB3)
- ✅ WebMvcConfigurer for interceptor registration
- ✅ Hibernate 5 Dialect specifics (PostgreSQL10Dialect)
- ✅ Spring Boot 2 property names (server.max-http-header-size, etc.)
- ✅ JDK 8 → 21 feature differences (Optional, Stream, String APIs)
- ✅ Spring Data JPA with pagination
- ✅ RestTemplate (legacy, will warn in SB3)
- ✅ Actuator endpoints

## Current Phase

**Mode**: BUILDING

${MODE == "PLANNING" ? "
### Planning Phase Instructions

**Your job: Create IMPLEMENTATION_PLAN.md ONLY. Do NOT implement code.**

1. Read `specs/*.md` to understand requirements
2. Break down into implementation tasks (order by dependency)
3. Identify risky areas (security config, JPA setup)
4. Write clear, actionable tasks in `IMPLEMENTATION_PLAN.md`
5. Add questions if requirements unclear

**Task Format:**
```markdown
## Task 1: Project Setup
- [ ] Create Maven project structure
- [ ] Configure pom.xml with SB 2.7.18, Java 8
- [ ] Add dependencies (web, security, jpa, validation, actuator)
- [ ] Create DemoApplication.java main class
**Risk**: Ensure H2 + PostgreSQL drivers both included for Dialect test
```

**Completion**: When plan is detailed and ready, add:
```
STATUS: PLANNING_COMPLETE
```
" : "
### Building Phase Instructions

**Your job: Implement tasks, test, commit, update plan.**

1. Pick the **highest priority incomplete task** from `IMPLEMENTATION_PLAN.md`
2. Investigate existing code
3. Implement the task
4. **Run backpressure tests** (from `AGENTS.md`)
5. Update `IMPLEMENTATION_PLAN.md` (mark complete, add learnings)
6. Update `AGENTS.md` with new insights
7. Git commit with clear message

**Backpressure Commands** (run after each task):
```bash
# Compile
mvn clean compile

# Test
mvn test

# Verify no javax.* leaking in wrong places
grep -r \"import jakarta\" src/ && echo \"ERROR: Found jakarta in SB2 project!\" && exit 1
```

**Completion**: When ALL tasks done and tests pass, add:
```
STATUS: COMPLETE
```
"}

## Code Quality Standards

### Java 8 Style
- Use `Optional.orElse()`, not `.or()` (Java 9+)
- Use `stream().collect(Collectors.toList())`, not `.toList()` (Java 16+)
- Use `new ArrayList<>(Arrays.asList(...))` for mutable lists
- No text blocks (Java 15+), use string concatenation or `String.format()`

### Spring Boot 2 Specifics
- Use `WebSecurityConfigurerAdapter` (extends it)
- Use `HandlerInterceptorAdapter` (extends it for interceptors)
- Use `.antMatchers()` in security config
- Use `.authorizeRequests()` (not `authorizeHttpRequests()`)
- Use `javax.*` imports (javax.servlet, javax.persistence, etc.)
- Use version-specific Hibernate Dialect (PostgreSQL10Dialect)
- Implement `WebMvcConfigurer` to register interceptors

### Testing
- `@SpringBootTest` for integration tests
- `@WebMvcTest` for controller tests
- `@DataJpaTest` for repository tests
- Mockito for mocking service layer
- Aim for 60-70% coverage

### Project Structure
```
src/main/java/com/example/demo/
├── DemoApplication.java
├── config/SecurityConfig.java, WebMvcConfig.java
├── controller/UserController.java, OrderController.java, StreamController.java
├── entity/User.java, Order.java
├── repository/UserRepository.java, OrderRepository.java
├── service/UserService.java, OrderService.java
├── interceptor/TimingInterceptor.java
└── filter/LoggingFilter.java
```

## Anti-Patterns (DO NOT DO)

❌ Use Jakarta imports (this is SB2 project!)
❌ Use Java 9+ APIs (Optional.or(), Stream.toList(), etc.)
❌ Use SecurityFilterChain (SB3 pattern)
❌ Use requestMatchers() (SB3 method)
❌ Use generic Hibernate Dialects (use version-specific for SB2)
❌ Implement HandlerInterceptor directly (use HandlerInterceptorAdapter in SB2)

## Verification

Before marking complete:
```bash
# 1. Check SB2 setup
grep "<version>2.7" pom.xml
grep "<java.version>1.8</java.version>" pom.xml

# 2. Check javax imports (should exist)
grep -r "import javax.servlet" src/main/java/ | wc -l  # >0
grep -r "import javax.persistence" src/main/java/ | wc -l  # >0

# 3. Check NO jakarta imports
! grep -r "import jakarta" src/

# 4. Build and test
mvn clean package

# 5. Run application
mvn spring-boot:run &
sleep 15
curl http://localhost:8080/actuator/health
kill %1
```

## Success Metrics

Project is complete when:
- ✅ Maven builds successfully (`mvn clean package`)
- ✅ All tests pass (60-70% coverage)
- ✅ Application starts on port 8080
- ✅ All endpoints return 200 (or appropriate status)
- ✅ Uses Spring Boot 2.7.18 + Java 8
- ✅ Uses javax.* imports throughout
- ✅ Uses WebSecurityConfigurerAdapter
- ✅ Uses version-specific Hibernate Dialect
- ✅ Ready for migration toolkit testing

---

**Remember**: This is a *Spring Boot 2* project designed to *test migration to SB3*. Don't accidentally build it as SB3!
