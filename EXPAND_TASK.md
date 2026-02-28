# Task: Expand Spring Boot 2 Demo with More Migration Cases

## Background
The project currently has two commits:
- `744d7e7` — Spring Boot 2.7.18 base (original SB2 code)
- `76115f3` — After OpenRewrite migration (current HEAD = SB3 state)

## Goal
Reset project back to SB2 state (744d7e7) and add MORE migration-relevant cases, then recommit as the new SB2 baseline.

## Step 1: Reset to SB2 baseline
```bash
git checkout 744d7e7 -- pom.xml src/main/java src/main/resources
```
Verify pom.xml has `<version>2.7.18</version>` and `<java.version>11</java.version>`.

## Step 2: Add More Migration Cases

### 2.1 — New file: `src/main/java/com/example/demo/config/CorsConfig.java`
Spring MVC CORS configuration using deprecated `CorsRegistry` + `WebMvcConfigurerAdapter` pattern (same class as WebConfig.java but for CORS specifically).
Actually just add a `addCorsMappings()` override method to the existing `WebConfig.java`.

### 2.2 — New file: `src/main/java/com/example/demo/config/AsyncConfig.java`
Spring async configuration using deprecated `AsyncConfigurerSupport` class:
```java
package com.example.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurerSupport;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import java.util.concurrent.Executor;

@Configuration
@EnableAsync
public class AsyncConfig extends AsyncConfigurerSupport {
    @Override
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("AsyncTask-");
        executor.initialize();
        return executor;
    }
}
```
**Migration target**: `AsyncConfigurerSupport` is removed in SB3 → should implement `AsyncConfigurer` interface directly.

### 2.3 — New file: `src/main/java/com/example/demo/config/SchedulingConfig.java`
Spring scheduling with deprecated `SchedulingConfigurerSupport`:
Actually use `SchedulingConfigurer` interface directly (already correct in SB3), but add the `@EnableScheduling` annotation and a simple scheduled task to show that pattern.

Actually add a simpler, more impactful case: **`@SpringBootTest` with `webEnvironment` and deprecated `TestRestTemplate` injection pattern using JUnit 4**.

### 2.3 (revised) — New file: `src/test/java/com/example/demo/UserControllerTest.java`
JUnit 4 test using deprecated Spring Boot test patterns:
```java
package com.example.demo;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.test.context.junit4.SpringRunner;
import static org.junit.Assert.assertNotNull;

@RunWith(SpringRunner.class)  // SB2: @RunWith(SpringRunner.class), SB3: @ExtendWith(SpringExtension.class) or just @SpringBootTest
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class UserControllerTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    public void contextLoads() {
        assertNotNull(restTemplate);
    }
}
```
**Migration targets**:
- `@RunWith(SpringRunner.class)` → `@ExtendWith(SpringExtension.class)`
- `org.junit.Test` → `org.junit.jupiter.api.Test`
- `org.junit.Assert.assertNotNull` → `org.junit.jupiter.api.Assertions.assertNotNull`

### 2.4 — Update `pom.xml`: Add JUnit 4 dependency explicitly
Add:
```xml
<dependency>
    <groupId>junit</groupId>
    <artifactId>junit</artifactId>
    <version>4.13.2</version>
    <scope>test</scope>
</dependency>
```
(Spring Boot 2 pulls JUnit 4 transitively, but make it explicit for clarity)

### 2.5 — New file: `src/main/java/com/example/demo/config/WebSocketConfig.java`
Using deprecated `AbstractWebSocketMessageBrokerConfigurer`:
```java
// AbstractWebSocketMessageBrokerConfigurer was removed in Spring 5.3
// Use WebSocketMessageBrokerConfigurer interface instead
```
Actually this requires spring-boot-starter-websocket dependency. Skip this.

### 2.5 (revised) — Update `src/main/java/com/example/demo/model/User.java`
Add more javax.* patterns:
- `javax.persistence.PrePersist` lifecycle callback
- `javax.persistence.Transient`
- `javax.persistence.Enumerated` + `javax.persistence.EnumType`
- Add an enum `UserStatus` with `ACTIVE`, `INACTIVE`

### 2.6 — New file: `src/main/java/com/example/demo/config/SpringSecurityConfig.java` (additional security patterns)
Add a `UserDetailsService` bean using deprecated `PasswordEncoder` import path or old `NoOpPasswordEncoder`.

Actually add to existing SecurityConfig.java:
- `InMemoryUserDetailsManager` with `User.withDefaultPasswordEncoder()` (deprecated in SB3)
- The `authorizeRequests()` method (already there) to keep

### 2.7 — Update `application.properties` with more SB2-specific keys:
```properties
# SB2 style - will be renamed by OpenRewrite
spring.datasource.initialization-mode=always
spring.security.filter.order=10
spring.mvc.pathmatch.use-suffix-pattern=true
spring.mvc.pathmatch.use-registered-suffix-pattern=true
server.max-http-header-size=8KB
```

### 2.8 — New file: `src/main/java/com/example/demo/actuator/CustomHealthIndicator.java`
Using SB2 deprecated Actuator pattern:
```java
package com.example.demo.actuator;

import org.springframework.boot.actuate.health.AbstractHealthIndicator;
import org.springframework.boot.actuate.health.Health;
import org.springframework.stereotype.Component;

@Component
public class CustomHealthIndicator extends AbstractHealthIndicator {
    @Override
    protected void doHealthCheck(Health.Builder builder) throws Exception {
        builder.up().withDetail("app", "running").withDetail("version", "2.7.18");
    }
}
```
**Note**: `AbstractHealthIndicator` is still supported in SB3 but the import path changes. This is a good test case.

### 2.9 — Update `src/main/java/com/example/demo/controller/UserController.java`
Add `@RequestMapping` at class level (which OpenRewrite may change to specific HTTP method annotations).
Also add `@Validated` at class level for constraint validation.

## Step 3: Verify `mvn compile -P` still passes with SB2
Run: `mvn compile test-compile`
Should succeed (or at worst show deprecation warnings, not errors).

## Step 4: Commit as new SB2 baseline
```bash
git add -A
git commit -m "feat: expand SB2 demo with more migration cases (JUnit4, AsyncConfig, more javax patterns, properties)"
```

## Step 5: Tag the SB2 baseline
```bash
git tag sb2-baseline
```

## Step 6: Run OpenRewrite migration again
```bash
mvn -U org.openrewrite.maven:rewrite-maven-plugin:run \
  -Drewrite.recipeArtifactCoordinates=org.openrewrite.recipe:rewrite-spring:LATEST \
  -Drewrite.activeRecipes=org.openrewrite.java.spring.boot3.UpgradeSpringBoot_3_3
```

## Step 7: Show diff and compile check
```bash
git diff
mvn compile test-compile
```

## Step 8: Update MIGRATION_REPORT.md with new findings
Append to the existing report what new cases were handled.

## Step 9: Commit migrated result
```bash
git add -A
git commit -m "feat: apply OpenRewrite migration on expanded SB2 project"
git tag sb3-migrated
```

## Completion
Run: `openclaw system event --text "Done: Expanded SB2 project migrated with OpenRewrite" --mode now`
