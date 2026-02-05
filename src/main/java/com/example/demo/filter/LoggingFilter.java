package com.example.demo.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Logging filter for HTTP requests.
 * 
 * IMPORTANT: This uses javax.servlet.Filter (will migrate to jakarta.servlet.Filter in SB3).
 * Uses:
 * - javax.servlet.Filter
 * - javax.servlet.FilterChain
 * - javax.servlet.FilterConfig
 * - javax.servlet.ServletException
 * - javax.servlet.ServletRequest/ServletResponse
 * - javax.servlet.http.HttpServletRequest/HttpServletResponse
 */
@Component
@Order(1)
public class LoggingFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(LoggingFilter.class);

    /**
     * Initialize the filter.
     * Uses javax.servlet.FilterConfig.
     */
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("LoggingFilter initialized");
    }

    /**
     * Filter incoming requests.
     * 
     * Uses javax.servlet.* classes:
     * - ServletRequest/ServletResponse
     * - HttpServletRequest/HttpServletResponse
     * - FilterChain
     */
    @Override
    public void doFilter(ServletRequest request, 
                        ServletResponse response, 
                        FilterChain chain) throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // Log request details
        String requestInfo = "%s %s".formatted(
                httpRequest.getMethod(),
                httpRequest.getRequestURI());
        
        String queryString = httpRequest.getQueryString();
        if (queryString != null && !queryString.isEmpty()) {
            requestInfo = requestInfo + "?" + queryString;
        }

        logger.debug("Incoming request: {} from IP: {}", 
                requestInfo, 
                httpRequest.getRemoteAddr());

        // Add custom header to response
        httpResponse.addHeader("X-Request-Logged", "true");

        // Continue with the filter chain
        chain.doFilter(request, response);

        // Log response details
        logger.debug("Outgoing response: {} - Status: {}", 
                requestInfo, 
                httpResponse.getStatus());
    }

    /**
     * Destroy the filter.
     */
    @Override
    public void destroy() {
        logger.info("LoggingFilter destroyed");
    }
}
