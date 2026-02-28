# Task: Add More SB2→3 Migration Cases (Round 4)

## Background
Project is currently in SB3 migrated state (HEAD: 245b8f4).
We need to:
1. Reset web-app/src back to sb2-with-common-lib state
2. Add 5 new migration cases to web-app
3. Update pom.xml to add required dependencies (httpclient 4.x, jackson)
4. Verify SB2 compiles
5. Commit as new SB2 baseline tag `sb2-round4`
6. Run OpenRewrite UpgradeSpringBoot_3_3 recipe on web-app
7. Show diff, verify compile, update MIGRATION_REPORT.md
8. Commit with tag `sb3-round4`

---

## Step 1: Reset to SB2 state
```bash
git checkout sb2-with-common-lib -- web-app/src/ web-app/pom.xml
```
Verify: web-app/pom.xml shows Spring Boot 2.7.18 parent (inherited from parent pom.xml which should also be SB2).
Also reset parent pom.xml if needed:
```bash
git checkout sb2-with-common-lib -- pom.xml
```

---

## Step 2: Add 5 New Migration Cases

### Case 1: HttpClient 4.x RestTemplate Config
**New file**: `web-app/src/main/java/com/example/demo/config/RestTemplateConfig.java`

```java
package com.example.demo.config;

import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate() {
        CloseableHttpClient httpClient = HttpClients.custom().build();
        HttpComponentsClientHttpRequestFactory requestFactory =
                new HttpComponentsClientHttpRequestFactory();
        requestFactory.setHttpClient(httpClient);
        requestFactory.setConnectTimeout(5000);    // deprecated in HttpClient 5
        requestFactory.setReadTimeout(30000);       // deprecated in HttpClient 5
        requestFactory.setConnectionRequestTimeout(10000); // deprecated in HttpClient 5
        return new RestTemplate(requestFactory);
    }
}
```

**Migration target**: `setConnectTimeout`/`setReadTimeout`/`setConnectionRequestTimeout` removed; HttpClient 4 → 5 API.

**Dependency to add** in web-app/pom.xml:
```xml
<dependency>
    <groupId>org.apache.httpcomponents</groupId>
    <artifactId>httpclient</artifactId>
    <version>4.5.14</version>
</dependency>
```

---

### Case 2: ResponseEntityExceptionHandler with HttpStatus
**New file**: `web-app/src/main/java/com/example/demo/exception/GlobalExceptionHandler.java`

```java
package com.example.demo.exception;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    // SB2: override uses HttpStatus, SB3: needs HttpStatusCode
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatus status,           // SB3: HttpStatusCode
            WebRequest request) {
        return ResponseEntity
                .status(status)
                .body("Validation failed: " + ex.getBindingResult().getFieldErrorCount() + " error(s)");
    }
}
```

**Migration target**: `HttpStatus status` parameter → `HttpStatusCode status`.

---

### Case 3: ResponseStatusException usage
**New file**: `web-app/src/main/java/com/example/demo/exception/UserNotFoundException.java`

```java
package com.example.demo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class UserNotFoundException extends RuntimeException {

    private final ResponseStatusException cause;

    public UserNotFoundException(Long id) {
        super("User not found: " + id);
        this.cause = new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + id);
    }

    public int getStatusCode() {
        return cause.getStatus().value();  // SB2: getStatus() → SB3: getStatusCode()
    }

    public String getReason() {
        return cause.getReason();
    }
}
```

Also add usage in UserService.java — add a method:
```java
// In UserService.java, add:
import com.example.demo.exception.UserNotFoundException;

public User getOrThrow(Long id) {
    return findById(id).orElseThrow(() -> new UserNotFoundException(id));
}
```

And in UserController.java add an endpoint using it:
```java
@GetMapping("/{id}/strict")
public User getStrict(@PathVariable Long id) {
    return userService.getOrThrow(id);
}
```

---

### Case 4: @Bean method returning void
**Update file**: `web-app/src/main/java/com/example/demo/config/WebConfig.java`

Add a method that returns void (not allowed in SB3):
```java
@Bean
public void initializeDefaults() {
    // SB3 ERROR: @Bean methods must not return void
    // This simulates a common mistake
    System.out.println("Defaults initialized");
}
```

---

### Case 5: MediaType UTF8 deprecated constants
**Update file**: `web-app/src/main/java/com/example/demo/controller/UserController.java`

Add a media type constant usage:
```java
// At top of class, add:
import org.springframework.http.MediaType;

// Change one endpoint to explicitly produce with the deprecated constant:
@GetMapping(produces = MediaType.APPLICATION_JSON_UTF8_VALUE)  // deprecated in SB3
public List<User> getAllUsers() {
    return ApiResponse.success(userService.findAll());  // keep the sb2 common-lib usage
}
```

Note: MediaType.APPLICATION_JSON_UTF8_VALUE is `"application/json;charset=UTF-8"` - it's marked @Deprecated in Spring 5.2.

---

## Step 3: Update web-app/pom.xml
Add httpclient 4.x dependency (for RestTemplateConfig to compile):
```xml
<!-- Apache HttpClient 4.x (for migration demo - SB2 era) -->
<dependency>
    <groupId>org.apache.httpcomponents</groupId>
    <artifactId>httpclient</artifactId>
    <version>4.5.14</version>
</dependency>
```

Also make sure `spring-boot-starter-web` is present (already there).

---

## Step 4: Verify SB2 Compiles
```bash
mvn install -N -q && mvn install -pl common-lib -q && mvn compile -pl web-app
```
Should see deprecation warnings but BUILD SUCCESS.

---

## Step 5: Commit as new SB2 baseline
```bash
git add -A
git commit -m "feat: add round 4 migration cases (HttpClient4, ResponseEntityExceptionHandler, ResponseStatusException, @Bean void, MediaType UTF8)"
git tag sb2-round4
```

---

## Step 6: Run OpenRewrite Migration
```bash
cd web-app && mvn -U org.openrewrite.maven:rewrite-maven-plugin:run \
  -Drewrite.recipeArtifactCoordinates=org.openrewrite.recipe:rewrite-spring:LATEST \
  -Drewrite.activeRecipes=org.openrewrite.java.spring.boot3.UpgradeSpringBoot_3_3
```
Or from root:
```bash
mvn -U org.openrewrite.maven:rewrite-maven-plugin:run \
  -Drewrite.recipeArtifactCoordinates=org.openrewrite.recipe:rewrite-spring:LATEST \
  -Drewrite.activeRecipes=org.openrewrite.java.spring.boot3.UpgradeSpringBoot_3_3 \
  -pl web-app
```

---

## Step 7: Verify and Report
1. `git diff web-app/src/`
2. `mvn install -N -q && mvn install -pl common-lib -q && mvn compile -pl web-app`
3. Append findings to MIGRATION_REPORT.md under "## Round 4 Migration Cases"

---

## Step 8: Commit
```bash
git add -A
git commit -m "feat: apply OpenRewrite migration on round 4 cases"
git tag sb3-round4
```

## Completion
Run: `openclaw system event --text "Done: Round 4 migration cases added and migrated" --mode now`
