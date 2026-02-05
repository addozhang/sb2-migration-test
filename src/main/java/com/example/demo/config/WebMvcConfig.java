package com.example.demo.config;

import com.example.demo.interceptor.TimingInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC configuration for registering interceptors.
 * 
 * Implements WebMvcConfigurer to register custom interceptors.
 * Note: WebMvcConfigurerAdapter was deprecated in Spring 5 and removed.
 * WebMvcConfigurer interface should be used instead.
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final TimingInterceptor timingInterceptor;

    // Constructor injection
    public WebMvcConfig(TimingInterceptor timingInterceptor) {
        this.timingInterceptor = timingInterceptor;
    }

    /**
     * Register interceptors.
     * TimingInterceptor is applied to /api/** endpoints.
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(timingInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/actuator/**", "/h2-console/**");
    }
}
