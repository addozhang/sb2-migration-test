package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Security configuration using WebSecurityConfigurerAdapter.
 * 
 * IMPORTANT: This uses the DEPRECATED WebSecurityConfigurerAdapter pattern (SB2).
 * In Spring Boot 3, this should be refactored to use:
 * - @Bean SecurityFilterChain filterChain(HttpSecurity http)
 * - authorizeHttpRequests() instead of authorizeRequests()
 * - requestMatchers() instead of antMatchers()
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    /**
     * Configure HTTP security.
     * 
     * Uses SB2 patterns:
     * - authorizeRequests() (SB3: authorizeHttpRequests())
     * - antMatchers() (SB3: requestMatchers())
     */
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            // Disable CSRF for API endpoints
            .csrf().disable()
            
            // Authorization configuration using SB2 patterns
            .authorizeRequests()
                // Actuator endpoints are public
                .antMatchers("/actuator/**").permitAll()
                // H2 console is public (for development)
                .antMatchers("/h2-console/**").permitAll()
                // DELETE on users requires ADMIN role
                .antMatchers(HttpMethod.DELETE, "/api/users/**").hasRole("ADMIN")
                // All other API endpoints require authentication
                .antMatchers("/api/**").authenticated()
                // Any other request is permitted
                .anyRequest().permitAll()
            .and()
            
            // Enable HTTP Basic authentication
            .httpBasic()
            .and()
            
            // Allow frames for H2 console
            .headers().frameOptions().sameOrigin();
    }

    /**
     * Configure in-memory authentication.
     * 
     * Uses SB2 pattern with AuthenticationManagerBuilder.
     */
    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.inMemoryAuthentication()
            // Regular user
            .withUser("user")
                .password(passwordEncoder().encode("password"))
                .roles("USER")
            .and()
            // Admin user
            .withUser("admin")
                .password(passwordEncoder().encode("admin"))
                .roles("ADMIN", "USER");
    }

    /**
     * Password encoder bean.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
