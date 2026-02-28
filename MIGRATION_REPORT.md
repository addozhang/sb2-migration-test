# Spring Boot 3 Migration Report

**Migration Tool**: OpenRewrite  
**Recipe**: `org.openrewrite.java.spring.boot3.UpgradeSpringBoot_3_3`  
**Date**: 2026-02-28  
**Result**: ✅ Compiles successfully after migration  

---

## Summary

Migrated from **Spring Boot 2.7.18** (Java 11) → **Spring Boot 3.3.13** (Java 17).  
7 files modified. All changes applied automatically by OpenRewrite — no manual fixes required.

---

## Changes Auto-Fixed by OpenRewrite

### 1. `pom.xml`
| Change | Before | After |
|--------|--------|-------|
| Spring Boot version | `2.7.18` | `3.3.13` |
| Java version | `11` | `17` |
| New dependency added | — | `jakarta.servlet:jakarta.servlet-api` |

### 2. `SecurityConfig.java` — Full rewrite
- **Removed**: `extends WebSecurityConfigurerAdapter` (deprecated/removed in Spring Security 6)
- **Replaced**: `configure(HttpSecurity)` override → `@Bean SecurityFilterChain filterChain(HttpSecurity)`
- **Updated**: `.csrf().disable()` → `.csrf(csrf -> csrf.disable())` (lambda DSL)
- **Updated**: `.authorizeRequests()` → `.authorizeHttpRequests()`
- **Updated**: `.antMatchers()` → `.requestMatchers()`
- **Updated**: `.httpBasic()` → `.httpBasic(withDefaults())`
- **Added**: `return http.build()`

### 3. `WebConfig.java`
- **Replaced**: `extends WebMvcConfigurerAdapter` → `implements WebMvcConfigurer`
- `WebMvcConfigurerAdapter` was deprecated in Spring 5; interface methods have defaults since Java 8

### 4. `LoggingInterceptor.java`
- **Replaced**: `extends HandlerInterceptorAdapter` → `implements HandlerInterceptor`
- **Migrated**: `javax.servlet.http.*` → `jakarta.servlet.http.*`

### 5. `UserController.java`
- **Migrated**: `javax.validation.Valid` → `jakarta.validation.Valid`

### 6. `User.java` (Model/Entity)
- **Migrated**: `javax.persistence.*` → `jakarta.persistence.*` (6 imports)
- **Migrated**: `javax.validation.constraints.*` → `jakarta.validation.constraints.*` (3 imports)

### 7. `application.properties`
- **Renamed**: `spring.datasource.initialization-mode` → `spring.sql.init.mode`

---

## What Still Needs Manual Review

No compilation errors remain. However, consider reviewing:

1. **Runtime behavior**: The H2 dialect `org.hibernate.dialect.H2Dialect` may emit a deprecation warning in Hibernate 6.x. Consider removing explicit dialect settings and letting Spring Boot auto-detect.
2. **Security configuration**: Verify the migrated `SecurityFilterChain` bean produces the same authorization behavior as the original `WebSecurityConfigurerAdapter` setup.
3. **Testing**: No test sources exist in this project. Consider adding integration tests to validate the migrated endpoints.
4. **Property deprecations**: `spring.jpa.properties.hibernate.dialect` and `spring.jpa.database-platform` may be redundant in Spring Boot 3.x — Hibernate 6 auto-detects dialects.

---

## Migration Categories

| Category | Count | Status |
|----------|-------|--------|
| `javax.*` → `jakarta.*` namespace migration | 11 imports across 3 files | ✅ Auto-fixed |
| Deprecated class removal (`WebSecurityConfigurerAdapter`) | 1 file | ✅ Auto-fixed |
| Deprecated class removal (`WebMvcConfigurerAdapter`) | 1 file | ✅ Auto-fixed |
| Deprecated class removal (`HandlerInterceptorAdapter`) | 1 file | ✅ Auto-fixed |
| Spring Security DSL migration (lambda style) | 1 file | ✅ Auto-fixed |
| Spring Boot property key rename | 1 property | ✅ Auto-fixed |
| Java version upgrade (11 → 17) | `pom.xml` | ✅ Auto-fixed |
| Spring Boot version upgrade (2.7.18 → 3.3.13) | `pom.xml` | ✅ Auto-fixed |

---

## Expanded Migration Run (Round 2)

Additional SB2 patterns were added and migrated. Below are the new findings.

### New Cases Added to SB2 Baseline

| Case | Description |
|------|-------------|
| `AsyncConfig.java` | `extends AsyncConfigurerSupport` (deprecated in SB3) |
| `UserControllerTest.java` | JUnit 4 test with `@RunWith(SpringRunner.class)`, `org.junit.Test`, `org.junit.Assert` |
| `User.java` expanded | Added `@PrePersist`, `@Transient`, `@Enumerated(EnumType.STRING)`, `UserStatus` enum |
| `SecurityConfig.java` expanded | Added `InMemoryUserDetailsManager` with `User.withDefaultPasswordEncoder()` |
| `WebConfig.java` expanded | Added `addCorsMappings()` override |
| `UserController.java` | Added `@Validated` at class level |
| `application.properties` | Added `spring.mvc.pathmatch.use-suffix-pattern`, `use-registered-suffix-pattern`, `server.max-http-header-size`, `spring.security.filter.order` |
| `CustomHealthIndicator.java` | `extends AbstractHealthIndicator` actuator pattern |
| `pom.xml` | Added explicit JUnit 4 + spring-boot-starter-test dependencies |

### New Migration Results

#### JUnit 4 → JUnit 5 (Jupiter)
- `@RunWith(SpringRunner.class)` → **removed** (unnecessary with `@SpringBootTest`)
- `org.junit.Test` → `org.junit.jupiter.api.Test`
- `org.junit.Assert.assertNotNull` → `org.junit.jupiter.api.Assertions.assertNotNull`
- JUnit 4 dependency **removed** from `pom.xml`

#### Additional `javax.*` → `jakarta.*`
- `javax.persistence.PrePersist` → `jakarta.persistence.PrePersist`
- `javax.persistence.Transient` → `jakarta.persistence.Transient`
- `javax.persistence.Enumerated` → `jakarta.persistence.Enumerated`
- `javax.persistence.EnumType` → `jakarta.persistence.EnumType`

#### Property Migrations
- `spring.mvc.pathmatch.use-suffix-pattern` → **commented out** (deprecated, no replacement)
- `spring.mvc.pathmatch.use-registered-suffix-pattern` → **commented out** (deprecated, no replacement)
- `server.max-http-header-size` → `server.max-http-request-header-size`

#### CORS Configuration
- `addCorsMappings()` override preserved as-is (compatible with `WebMvcConfigurer` interface)

#### Security Enhancements
- `@Override` on `userDetailsService()` became invalid after `WebSecurityConfigurerAdapter` removal → **manual fix required** (removed `@Override`)
- `User.withDefaultPasswordEncoder()` preserved (still deprecated but functional in SB3)

#### AsyncConfig
- `AsyncConfigurerSupport` was **NOT migrated** by OpenRewrite — still extends the deprecated class
- **Manual migration needed**: change `extends AsyncConfigurerSupport` → `implements AsyncConfigurer`

#### CustomHealthIndicator
- `AbstractHealthIndicator` preserved as-is (still supported in SB3, no migration needed)

### Manual Fixes Required After OpenRewrite

| File | Issue | Fix |
|------|-------|-----|
| `SecurityConfig.java` | `@Override` on `userDetailsService()` invalid after removing `WebSecurityConfigurerAdapter` | Removed `@Override` annotation |
| `AsyncConfig.java` | `AsyncConfigurerSupport` not auto-migrated | Needs manual change to `implements AsyncConfigurer` |

### Updated Migration Categories

| Category | Count | Status |
|----------|-------|--------|
| `javax.*` → `jakarta.*` namespace migration | 15 imports across 3 files | ✅ Auto-fixed |
| JUnit 4 → JUnit 5 migration | 1 test file, 3 annotation/import changes | ✅ Auto-fixed |
| Deprecated property commenting | 2 properties | ✅ Auto-fixed |
| Property key rename (`server.max-http-header-size`) | 1 property | ✅ Auto-fixed |
| `@Override` removal after adapter removal | 1 occurrence | ⚠️ Manual fix |
| `AsyncConfigurerSupport` → `AsyncConfigurer` | 1 file | ❌ Not auto-fixed |

---

## Custom Common-Lib Migration (Round 3 — Custom OpenRewrite Recipe)

**Scenario**: Internal `common-lib` module simulating company library APIs (v1 → v2).  
**Recipe**: `com.example.recipes.MigrateCommonLibV2` — YAML-based declarative recipe  
**Recipe location**: `migration-recipes/src/main/resources/META-INF/rewrite/common-lib-migration.yml`  
**Plugin**: `rewrite-maven-plugin` 5.47.3, `rewrite-java` 8.42.4  
**Result**: ✅ All 5 transformations applied. Compiles successfully.

### Project Structure Change

Converted from single-module to multi-module Maven project:

| Module | Purpose |
|----|-----|
| `common-lib` | Deprecated v1 APIs + new v2 replacements |
| `web-app` | Existing demo app (depends on common-lib) |
| `migration-recipes` | Custom OpenRewrite YAML recipe |

### Recipe Transformations

| # | Recipe | Old API | New API | Status |
|----|--------|---------|---------|--------|
| 1 | `ChangeMethodName` | `ApiResponse.success(..)` | `ApiResult.ok(..)` | ✅ Auto-fixed |
| 2 | `ChangeMethodName` | `ApiResponse.fail(..)` | `ApiResult.error(..)` | ✅ Auto-fixed |
| 3 | `ChangeType` | `com.example.common.response.ApiResponse` | `com.example.common.response.ApiResult` | ✅ Auto-fixed |
| 4 | `ChangeType` | `com.example.common.annotation.RequireLogin` | `com.example.common.annotation.Authenticated` | ✅ Auto-fixed |
| 5 | `ChangeType` | `com.example.common.util.StringUtil` | `org.springframework.util.StringUtils` | ✅ Auto-fixed |

### Files Modified by Recipe

**`web-app/src/main/java/com/example/demo/controller/UserController.java`**:

| Change | Before | After |
|----|----|----|
| Class annotation | `@RequireLogin` | `@Authenticated` |
| Import | `com.example.common.response.ApiResponse` | `com.example.common.response.ApiResult` |
| Import | `com.example.common.annotation.RequireLogin` | `com.example.common.annotation.Authenticated` |
| Import | `com.example.common.util.StringUtil` | `org.springframework.util.StringUtils` |
| Return types | `ApiResponse<List<User>>`, `ApiResponse<User>`, `ApiResponse<Void>` | `ApiResult<List<User>>`, `ApiResult<User>`, `ApiResult<Void>` |
| Static factory | `ApiResponse.success(data)` | `ApiResult.ok(data)` |
| Static factory | `ApiResponse.fail(msg)` | `ApiResult.error(msg)` |
| Util call | `StringUtil.isEmpty(s)` | `StringUtils.isEmpty(s)` |

### Notes

1. **Method rename + type rename ordering**: `ChangeMethodName` recipes run before `ChangeType` so method patterns match on the original type. This is the correct recipe ordering.
2. **StringUtil → StringUtils**: The type migration succeeded. The method name `isEmpty` was preserved (not changed to `hasText`) because negation logic cannot be expressed in YAML-only recipes. This is noted as a known limitation — semantic inversion requires a custom Java-based recipe.
3. **No manual fixes required**: All 5 transformations applied cleanly with zero compilation errors.
