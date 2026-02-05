package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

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
public class SecurityConfig {

    /**
     * Configure HTTP security.
     * 
     * Uses SB2 patterns:
     * - authorizeRequests() (SB3: authorizeHttpRequests())
     * - antMatchers() (SB3: requestMatchers())
     */
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF for API endpoints
                .csrf(csrf -> csrf.disable())

                // Authorization configuration using SB2 patterns
                .authorizeHttpRequests(requests -> requests
                        // Actuator endpoints are public
                        .requestMatchers("/actuator/**").permitAll()
                        // H2 console is public (for development)
                        .requestMatchers("/h2-console/**").permitAll()
                        // DELETE on users requires ADMIN role
                        .requestMatchers(HttpMethod.DELETE, "/api/users/**").hasRole("ADMIN")
                        // All other API endpoints require authentication
                        .requestMatchers("/api/**").authenticated()
                        // Any other request is permitted
                        .anyRequest().permitAll())

                // Enable HTTP Basic authentication
                .httpBasic(withDefaults())

                // Allow frames for H2 console
                .headers(headers -> headers.frameOptions(options -> options.sameOrigin()));
        return http.build();
    }

    /**
     * Configure in-memory authentication.
     * 
     * Uses SB2 pattern with AuthenticationManagerBuilder.
     */
    @Bean
    InMemoryUserDetailsManager inMemoryAuthManager() throws Exception {
        return new InMemoryUserDetailsManager(
            User.builder()
                .username("user")
                .password(passwordEncoder().encode("password"))
                .roles("USER")
                .build(),
            User.builder()
                .username("admin")
                .password(passwordEncoder().encode("admin"))
                .roles("ADMIN", "USER")
                .build()
        );
    }

    /**
     * Password encoder bean.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
