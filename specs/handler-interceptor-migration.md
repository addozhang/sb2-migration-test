# HandlerInterceptorAdapter 迁移说明

## Spring Boot 2 实现 (当前)

### TimingInterceptor.java

```java
package com.example.demo.interceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

@Component
public class TimingInterceptor extends HandlerInterceptorAdapter {
    
    private static final Logger log = LoggerFactory.getLogger(TimingInterceptor.class);
    private static final String START_TIME = "startTime";
    
    @Override
    public boolean preHandle(HttpServletRequest request, 
                            HttpServletResponse response, 
                            Object handler) throws Exception {
        long startTime = System.currentTimeMillis();
        request.setAttribute(START_TIME, startTime);
        log.info("Request URL: {} started at {}", request.getRequestURI(), startTime);
        return true;
    }
    
    @Override
    public void afterCompletion(HttpServletRequest request, 
                               HttpServletResponse response, 
                               Object handler, 
                               Exception ex) throws Exception {
        long startTime = (Long) request.getAttribute(START_TIME);
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        
        log.info("Request URL: {} completed in {} ms", 
                request.getRequestURI(), duration);
    }
}
```

### WebMvcConfig.java (Spring Boot 2)

```java
package com.example.demo.config;

import com.example.demo.interceptor.TimingInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    
    @Autowired
    private TimingInterceptor timingInterceptor;
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(timingInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/actuator/**");
    }
}
```

---

## Spring Boot 3 迁移 (预期)

### 关键变化

1. **HandlerInterceptorAdapter 类已移除**
   - Spring Framework 5.3+ 废弃
   - Spring Boot 3 完全移除

2. **替代方案**: 直接实现 `HandlerInterceptor` 接口
   - 接口提供了默认方法实现
   - 只需覆写需要的方法

### TimingInterceptor.java (Spring Boot 3)

```java
package com.example.demo.interceptor;

import jakarta.servlet.http.HttpServletRequest;  // ← jakarta.*
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;  // ← 接口，非 Adapter

@Component
public class TimingInterceptor implements HandlerInterceptor {  // ← implements
    
    private static final Logger log = LoggerFactory.getLogger(TimingInterceptor.class);
    private static final String START_TIME = "startTime";
    
    @Override
    public boolean preHandle(HttpServletRequest request, 
                            HttpServletResponse response, 
                            Object handler) throws Exception {
        long startTime = System.currentTimeMillis();
        request.setAttribute(START_TIME, startTime);
        log.info("Request URL: {} started at {}", request.getRequestURI(), startTime);
        return true;
    }
    
    @Override
    public void afterCompletion(HttpServletRequest request, 
                               HttpServletResponse response, 
                               Object handler, 
                               Exception ex) throws Exception {
        long startTime = (Long) request.getAttribute(START_TIME);
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        
        log.info("Request URL: {} completed in {} ms", 
                request.getRequestURI(), duration);
    }
}
```

### WebMvcConfig.java (无变化)

```java
// WebMvcConfig 在 Spring Boot 3 中保持不变
// WebMvcConfigurer 接口继续使用
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    
    @Autowired
    private TimingInterceptor timingInterceptor;
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(timingInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/actuator/**");
    }
}
```

---

## 迁移检查清单

### 自动迁移 (OpenRewrite 可处理)

- ✅ `extends HandlerInterceptorAdapter` → `implements HandlerInterceptor`
- ✅ `import javax.servlet.*` → `import jakarta.servlet.*`
- ✅ 移除 `@Override` 上的 `throws Exception` (如果接口不需要)

### 手动检查

- ⚠️ 确认所有需要的方法都已覆写
- ⚠️ 检查异常处理逻辑
- ⚠️ 测试拦截器在 SB3 中的行为

---

## HandlerInterceptor 接口方法

Spring Boot 3 中，`HandlerInterceptor` 提供三个默认方法：

```java
public interface HandlerInterceptor {
    
    // 在请求处理前调用
    default boolean preHandle(HttpServletRequest request, 
                             HttpServletResponse response, 
                             Object handler) throws Exception {
        return true;
    }
    
    // 在请求处理后、视图渲染前调用
    default void postHandle(HttpServletRequest request, 
                           HttpServletResponse response, 
                           Object handler, 
                           ModelAndView modelAndView) throws Exception {
    }
    
    // 在整个请求完成后调用
    default void afterCompletion(HttpServletRequest request, 
                                HttpServletResponse response, 
                                Object handler, 
                                Exception ex) throws Exception {
    }
}
```

**只需覆写需要的方法** - 其他方法使用默认实现。

---

## 其他类似的 Adapter 类

Spring Boot 2 → 3 中同样被移除或废弃的 Adapter 类：

### 1. WebMvcConfigurerAdapter (已在 SB2.7 废弃)
- **SB2**: `extends WebMvcConfigurerAdapter`
- **SB3**: `implements WebMvcConfigurer` (接口有默认方法)

### 2. WebSecurityConfigurerAdapter (SB3 移除)
- **SB2**: `extends WebSecurityConfigurerAdapter`
- **SB3**: 使用 `SecurityFilterChain` bean

### 3. AsyncConfigurerSupport
- **SB2**: `extends AsyncConfigurerSupport`
- **SB3**: `implements AsyncConfigurer`

### 4. SchedulingConfigurerSupport
- **SB2**: `extends SchedulingConfigurerSupport`
- **SB3**: `implements SchedulingConfigurer`

---

## 验证脚本

添加到 `validate.sh`:

```bash
#!/bin/bash

echo "=== Checking HandlerInterceptorAdapter migration ==="

# Spring Boot 2 应该有
grep -r "extends HandlerInterceptorAdapter" src/main/java/ && \
  echo "✅ SB2: Found HandlerInterceptorAdapter" || \
  echo "❌ SB2: Missing HandlerInterceptorAdapter"

# Spring Boot 3 应该没有
grep -r "HandlerInterceptorAdapter" src/main/java/ && \
  echo "❌ SB3: Still using HandlerInterceptorAdapter (should use HandlerInterceptor)" || \
  echo "✅ SB3: No HandlerInterceptorAdapter found"

# Spring Boot 3 应该使用接口
grep -r "implements HandlerInterceptor" src/main/java/ && \
  echo "✅ SB3: Using HandlerInterceptor interface" || \
  echo "⚠️ SB3: No HandlerInterceptor implementations found"
```

---

## 测试用例

确保拦截器在迁移后仍正常工作：

```java
@SpringBootTest
@AutoConfigureMockMvc
public class TimingInterceptorTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    public void testInterceptorIsApplied() throws Exception {
        mockMvc.perform(get("/api/users"))
               .andExpect(status().isOk());
        
        // 检查日志中是否有 timing 信息
        // 或使用 @Captor 捕获日志输出
    }
    
    @Test
    public void testActuatorExcluded() throws Exception {
        // Actuator 端点应该不被拦截
        mockMvc.perform(get("/actuator/health"))
               .andExpect(status().isOk());
    }
}
```

---

## 参考资料

- [Spring Framework 5.3 Migration Guide](https://github.com/spring-projects/spring-framework/wiki/Upgrading-to-Spring-Framework-5.x#deprecated-classes)
- [Spring Boot 3.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Migration-Guide)
- [HandlerInterceptor JavaDoc](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/web/servlet/HandlerInterceptor.html)
