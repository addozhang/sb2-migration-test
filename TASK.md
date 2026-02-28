# Task: Build Spring Boot 2 Demo Project for OpenRewrite Migration

## Goal
Create a focused Spring Boot 2.7.x project that demonstrates key migration scenarios
from Spring Boot 2 → 3. The project should be simple, buildable, and cover the most
important migration points.

## Phase 1: Build Spring Boot 2 Project

### Tech Stack
- Spring Boot 2.7.18
- Java 11 (LTS, compatible with both SB2 and JDK 17 migration target)
- Maven
- Spring Web (REST API)
- Spring Data JPA + H2 (in-memory DB)
- Spring Security (basic config)
- Spring Actuator
- javax.* namespace (NOT jakarta.*)
- Bean Validation (javax.validation)

### Project Structure
```
openrewrite-migration-demo/
├── pom.xml                          # Spring Boot 2.7.18 parent
└── src/
    └── main/
        ├── java/com/example/demo/
        │   ├── DemoApplication.java
        │   ├── controller/
        │   │   └── UserController.java       # REST API with @RequestMapping
        │   ├── model/
        │   │   └── User.java                 # JPA entity with javax.persistence
        │   ├── repository/
        │   │   └── UserRepository.java       # Spring Data JPA
        │   ├── service/
        │   │   └── UserService.java
        │   ├── config/
        │   │   ├── SecurityConfig.java       # extends WebSecurityConfigurerAdapter
        │   │   └── WebConfig.java            # extends WebMvcConfigurerAdapter
        │   └── interceptor/
        │       └── LoggingInterceptor.java   # extends HandlerInterceptorAdapter
        └── resources/
            └── application.properties
```

### Key Migration Points to Include

1. **javax → jakarta namespace**
   - `javax.persistence.*` in User.java (JPA entity)
   - `javax.validation.constraints.*` in User.java (Bean Validation)
   - `javax.servlet.*` in LoggingInterceptor.java

2. **Spring Security**
   - `SecurityConfig extends WebSecurityConfigurerAdapter` (deprecated in SB3)
   - `configure(HttpSecurity)` method override
   - `authorizeRequests()` (replaced by `authorizeHttpRequests()` in SB3)

3. **Spring MVC**
   - `WebConfig extends WebMvcConfigurerAdapter` (removed in SB3)
   - `LoggingInterceptor extends HandlerInterceptorAdapter` (removed in SB3)

4. **Properties**
   - `spring.datasource.initialization-mode=always` → `spring.sql.init.mode=always`
   - `spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect`

### Requirements
- Project MUST compile with Java 11 + Maven (`mvn compile`)
- All the migration-target patterns listed above MUST be present
- Keep it simple - no complex business logic needed
- Add a simple `schema.sql` and `data.sql` if needed

## Phase 2: Run OpenRewrite Migration (after Phase 1 is done)

Once Phase 1 is complete and committed, run OpenRewrite migration:

```bash
mvn -U org.openrewrite.maven:rewrite-maven-plugin:run \
  -Drewrite.recipeArtifactCoordinates=org.openrewrite.recipe:rewrite-spring:LATEST \
  -Drewrite.activeRecipes=org.openrewrite.java.spring.boot3.UpgradeSpringBoot_3_3
```

Then:
1. Show the git diff to see what changed
2. Try to compile with JDK 17 (if available) or just show the changes
3. Create a summary report of what OpenRewrite changed

## Completion Notification
When Phase 1 is fully done (project compiles with `mvn compile`), run:
openclaw system event --text "Done: Spring Boot 2 demo project built and compiles successfully" --mode now

When Phase 2 is done, run:
openclaw system event --text "Done: OpenRewrite migration completed - check git diff for results" --mode now
