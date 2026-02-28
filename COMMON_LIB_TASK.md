# Task: Add Custom Common Lib + Write Custom OpenRewrite Recipe

## Background
The project is currently on tag `sb3-migrated` (SB3 state).
We need to:
1. Reset main source to `sb2-baseline` state
2. Add a fake "common lib" that simulates internal company library APIs
3. Write a custom OpenRewrite Recipe to migrate those APIs
4. Run the custom recipe and verify

## The Scenario
Many teams have internal common libraries like:
- `com.company.common:common-utils` — utility classes
- `com.company.common:common-web` — base controller/response wrapper
- `com.company.common:common-security` — auth/token helpers

When migrating to SB3, these common libs also need updated APIs.
We'll simulate this with a local module structure.

---

## Step 1: Reset to SB2 baseline
```bash
git checkout sb2-baseline -- pom.xml src/
```
Verify: pom.xml shows Spring Boot 2.7.18

---

## Step 2: Convert to Multi-Module Maven Project

Transform to:
```
openrewrite-migration-demo/
├── pom.xml                          (parent POM)
├── common-lib/
│   ├── pom.xml
│   └── src/main/java/com/example/common/
│       ├── response/
│       │   ├── ApiResponse.java      # Old API: ApiResponse.success(data), ApiResponse.fail(msg)
│       │   └── PageResponse.java     # Old API: PageResponse.of(list, total)
│       ├── util/
│       │   ├── StringUtil.java       # Old API: StringUtil.isEmpty(s) → replaced by StringUtils
│       │   └── DateUtil.java         # Old API: DateUtil.format(date, pattern) → new API
│       └── annotation/
│           └── RequireLogin.java     # Old annotation, replaced by @Authenticated in v2
├── web-app/
│   ├── pom.xml
│   └── src/main/java/com/example/demo/
│       └── (all existing source files moved here)
```

### Step 2.1: Create parent POM
Parent POM at root, packaging=pom, with two modules: `common-lib` and `web-app`.
Spring Boot 2.7.18 managed in parent.

### Step 2.2: Create common-lib module

**`common-lib/src/main/java/com/example/common/response/ApiResponse.java`**:
```java
package com.example.common.response;

/**
 * @deprecated Use ApiResult instead. Will be removed in v2.0.
 * Migration: ApiResponse.success(data) → ApiResult.ok(data)
 *            ApiResponse.fail(msg)     → ApiResult.error(msg)
 */
@Deprecated
public class ApiResponse<T> {
    private int code;
    private String message;
    private T data;

    private ApiResponse(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(200, "success", data);
    }

    public static <T> ApiResponse<T> fail(String message) {
        return new ApiResponse<>(500, message, null);
    }

    // getters/setters...
}
```

**`common-lib/src/main/java/com/example/common/response/ApiResult.java`** (new API, v2):
```java
package com.example.common.response;

/**
 * New API replacing ApiResponse in common-lib v2.0
 */
public class ApiResult<T> {
    private int code;
    private String message;
    private T data;

    private ApiResult(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> ApiResult<T> ok(T data) {
        return new ApiResult<>(200, "success", data);
    }

    public static <T> ApiResult<T> error(String message) {
        return new ApiResult<>(500, message, null);
    }

    // getters/setters...
}
```

**`common-lib/src/main/java/com/example/common/annotation/RequireLogin.java`** (old):
```java
package com.example.common.annotation;

import java.lang.annotation.*;

/**
 * @deprecated Use @Authenticated instead.
 */
@Deprecated
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireLogin {
    boolean required() default true;
}
```

**`common-lib/src/main/java/com/example/common/annotation/Authenticated.java`** (new):
```java
package com.example.common.annotation;

import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface Authenticated {
    boolean required() default true;
}
```

**`common-lib/src/main/java/com/example/common/util/StringUtil.java`** (old):
```java
package com.example.common.util;

/**
 * @deprecated Use org.springframework.util.StringUtils instead.
 */
@Deprecated
public class StringUtil {
    public static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }
    public static boolean isNotEmpty(String s) {
        return !isEmpty(s);
    }
    public static String trim(String s) {
        return s == null ? null : s.trim();
    }
}
```

### Step 2.3: Move existing demo app to `web-app` module
Move `src/` → `web-app/src/`, update web-app's pom.xml to depend on `common-lib`.

### Step 2.4: Update UserController to USE the old common lib APIs
```java
// UserController.java - add usage of deprecated common-lib APIs:
import com.example.common.response.ApiResponse;  // old API
import com.example.common.annotation.RequireLogin; // old annotation
import com.example.common.util.StringUtil;          // old util

@RequireLogin  // old annotation on class
public class UserController {
    
    @GetMapping
    public ApiResponse<List<User>> getAllUsers() {  // uses old response type
        return ApiResponse.success(userService.findAll());  // old static factory
    }
    
    @PostMapping
    public ApiResponse<User> createUser(@Valid @RequestBody User user) {
        if (StringUtil.isEmpty(user.getName())) {  // old util
            return ApiResponse.fail("Name cannot be empty");
        }
        return ApiResponse.success(userService.save(user));
    }
    
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteUser(@PathVariable Long id) {
        userService.deleteById(id);
        return ApiResponse.success(null);
    }
}
```

### Step 2.5: Verify multi-module build works
```bash
mvn compile -pl common-lib
mvn compile -pl web-app
```

---

## Step 3: Commit as New SB2 Baseline with Common Lib
```bash
git add -A
git commit -m "feat: add common-lib module with deprecated APIs used in web-app"
git tag sb2-with-common-lib
```

---

## Step 4: Write Custom OpenRewrite Recipe

Create a new Maven module `migration-recipes/` for the custom recipes.

### Step 4.1: Create `migration-recipes/pom.xml`
```xml
<dependencies>
    <dependency>
        <groupId>org.openrewrite</groupId>
        <artifactId>rewrite-java</artifactId>
        <version>8.x.x</version>  <!-- use LATEST from Maven central -->
    </dependency>
</dependencies>
```

### Step 4.2: Create YAML-based declarative recipes (EASIER, start with these)

**`migration-recipes/src/main/resources/META-INF/rewrite/common-lib-migration.yml`**:

```yaml
---
type: specs.openrewrite.org/v1beta/recipe
name: com.example.recipes.MigrateCommonLibV2
displayName: Migrate com.example.common-lib from v1 to v2
description: Migrates deprecated ApiResponse to ApiResult, @RequireLogin to @Authenticated, and StringUtil to Spring's StringUtils
recipeList:
  # 1. ApiResponse.success(data) → ApiResult.ok(data)
  - org.openrewrite.java.ChangeMethodName:
      methodPattern: com.example.common.response.ApiResponse success(..)
      newMethodName: ok
  # 2. ApiResponse.fail(msg) → ApiResult.error(msg)
  - org.openrewrite.java.ChangeMethodName:
      methodPattern: com.example.common.response.ApiResponse fail(..)
      newMethodName: error
  # 3. Change return type ApiResponse → ApiResult
  - org.openrewrite.java.ChangeType:
      oldFullyQualifiedTypeName: com.example.common.response.ApiResponse
      newFullyQualifiedTypeName: com.example.common.response.ApiResult
  # 4. @RequireLogin → @Authenticated
  - org.openrewrite.java.ChangeType:
      oldFullyQualifiedTypeName: com.example.common.annotation.RequireLogin
      newFullyQualifiedTypeName: com.example.common.annotation.Authenticated
  # 5. StringUtil.isEmpty → StringUtils.hasLength (negated) or just change the class
  - org.openrewrite.java.ChangeType:
      oldFullyQualifiedTypeName: com.example.common.util.StringUtil
      newFullyQualifiedTypeName: org.springframework.util.StringUtils
  # 6. StringUtil.isEmpty → !StringUtils.hasText  (method rename)
  - org.openrewrite.java.ChangeMethodName:
      methodPattern: org.springframework.util.StringUtils isEmpty(..)
      newMethodName: hasText
```

**Wait** — the `StringUtil.isEmpty` → `!StringUtils.hasText` case requires negation which YAML recipes can't do alone.
Instead, just migrate `StringUtil` class reference and note the manual step in comments.

### Step 4.3: Add rewrite.yml to web-app
```yaml
# web-app/rewrite.yml
---
type: specs.openrewrite.org/v1beta/recipe
name: com.example.webapp.AllMigrations
recipeList:
  - org.openrewrite.java.spring.boot3.UpgradeSpringBoot_3_3
  - com.example.recipes.MigrateCommonLibV2
```

### Step 4.4: Configure rewrite-maven-plugin in web-app/pom.xml
```xml
<plugin>
    <groupId>org.openrewrite.maven</groupId>
    <artifactId>rewrite-maven-plugin</artifactId>
    <version>5.x.x</version>
    <configuration>
        <activeRecipes>
            <recipe>com.example.recipes.MigrateCommonLibV2</recipe>
        </activeRecipes>
    </configuration>
    <dependencies>
        <dependency>
            <groupId>com.example</groupId>
            <artifactId>migration-recipes</artifactId>
            <version>0.0.1-SNAPSHOT</version>
        </dependency>
    </dependencies>
</plugin>
```

---

## Step 5: Run Custom Recipe
```bash
# First install migration-recipes locally
mvn install -pl migration-recipes

# Then run custom recipe on web-app
mvn rewrite:run -pl web-app \
  -Drewrite.activeRecipes=com.example.recipes.MigrateCommonLibV2
```

---

## Step 6: Verify & Report
1. `git diff web-app/src/` — show what changed
2. `mvn compile -pl web-app` — should compile
3. Update MIGRATION_REPORT.md with custom recipe findings
4. Commit: `git commit -m "feat: custom OpenRewrite recipe for common-lib v1→v2 migration"`
5. Tag: `git tag sb2-custom-recipe-applied`

---

## Completion
Run: `openclaw system event --text "Done: Custom OpenRewrite recipe for common-lib migration complete" --mode now`
