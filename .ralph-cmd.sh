opencode run --model github-copilot/claude-opus-4.5 "\You are in **PLANNING MODE** for a Spring Boot 2.7 + JDK 8 test project.

## Context Files

Read these to understand the project:
- `specs/project-structure.md` - Architecture
- `specs/features.md` - Feature requirements
- `specs/endpoints.md` - API specifications
- `AGENTS.md` - Build/test commands

## Your Job: Create IMPLEMENTATION_PLAN.md ONLY

**DO NOT write code. DO NOT implement anything.**

Your task is to:
1. Read and understand all specs
2. Break requirements into ordered, actionable tasks
3. Identify dependencies between tasks
4. Note risks and edge cases
5. Write clear task list in `IMPLEMENTATION_PLAN.md`

## Task Breakdown Guidelines

### Phase 1: Project Scaffold (2-3 tasks)
- Maven project structure
- pom.xml with all dependencies
- application.properties with SB2 property names
- Main application class

### Phase 2: Core Entities & Repositories (2-3 tasks)
- JPA entities with javax.persistence
- Relationships (@OneToMany, @ManyToOne)
- Spring Data repositories
- Custom queries

### Phase 3: Services (2 tasks)
- Business logic layer
- RestTemplate usage (for external calls)
- Constructor injection

### Phase 4: Controllers (3 tasks)
- UserController (CRUD + validation)
- OrderController (pagination)
- StreamController (JDK 8 vs 21 features)

### Phase 5: Security (1 task)
- SecurityConfig extending WebSecurityConfigurerAdapter
- Basic auth with in-memory users
- antMatchers() + authorizeRequests()

### Phase 5.1: Interceptors & MVC Config (1 task)
- TimingInterceptor extending HandlerInterceptorAdapter
- WebMvcConfig implementing WebMvcConfigurer
- Register interceptor for specific paths

### Phase 6: Filters & Cross-Cutting (1 task)
- LoggingFilter using javax.servlet.Filter
- @PostConstruct / @PreDestroy examples

### Phase 7: Tests (3-4 tasks)
- Controller tests (@WebMvcTest)
- Service tests (Mockito)
- Repository tests (@DataJpaTest)
- Integration tests

### Phase 8: Validation (1 task)
- Run all tests
- Start application
- Verify endpoints
- Check javax imports

## Task Format

```markdown
## Task 1: Project Setup

**Goal**: Create Maven project structure with Spring Boot 2.7.18 + Java 8

**Steps**:
- [ ] Create standard Maven directory structure
- [ ] Write pom.xml:
  - Spring Boot 2.7.18 parent
  - Java 1.8
  - Dependencies: web, security, jpa, validation, actuator, h2, postgresql
- [ ] Create com.example.demo package structure
- [ ] Create DemoApplication.java with @SpringBootApplication

**Validation**: `mvn clean compile` succeeds

**Risks**: None

**Dependencies**: None (first task)

---

## Task 2: Configuration Files

**Goal**: Set up application.properties with Spring Boot 2 property names

**Steps**:
- [ ] Create application.properties with:
  - H2 datasource config
  - PostgreSQL Dialect config (spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQL10Dialect)
  - Spring Boot 2 properties (server.max-http-header-size, spring.datasource.data)
  - Actuator exposure config
- [ ] Create data.sql with test data

**Validation**: Application starts without errors

**Risks**: Dialect spelling must be exact

**Dependencies**: Task 1

---
```

## Key Considerations

### Must Use Spring Boot 2 Patterns
- WebSecurityConfigurerAdapter (not SecurityFilterChain)
- HandlerInterceptorAdapter (not HandlerInterceptor direct impl)
- antMatchers() (not requestMatchers())
- authorizeRequests() (not authorizeHttpRequests())
- javax.* imports (not jakarta.*)
- Version-specific Hibernate Dialect

### Must Use Java 8 APIs
- Optional.orElse() (not .or())
- stream().collect(Collectors.toList()) (not .toList())
- String concatenation (no text blocks)

### Test Coverage
- Controller: @WebMvcTest with MockMvc
- Service: @SpringBootTest with Mockito
- Repository: @DataJpaTest with H2
- Target: 60-70% coverage

## Questions to Address

If specs are unclear, note questions like:
- Should User and Order have bidirectional relationship?
- What validation rules for User entity?
- Should OrderService make real HTTP calls or mock them?

## Completion Signal

When the plan is complete and detailed enough, add:

```
STATUS: PLANNING_COMPLETE
```

Do NOT add this until plan is thorough!

---

**Remember**: You are PLANNING, not implementing. Create a clear roadmap for the building phase."
