package com.example.demo.interceptor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Timing interceptor that logs request processing time.
 * 
 * IMPORTANT: This extends HandlerInterceptorAdapter (DEPRECATED in SB2.7).
 * In Spring Boot 3, this should directly implement HandlerInterceptor interface:
 * - implements HandlerInterceptor (not extends HandlerInterceptorAdapter)
 * - Uses jakarta.servlet.* instead of javax.servlet.*
 */
@Component
public class TimingInterceptor extends HandlerInterceptorAdapter {

    private static final Logger logger = LoggerFactory.getLogger(TimingInterceptor.class);
    
    private static final String START_TIME_ATTRIBUTE = "requestStartTime";

    /**
     * Pre-handle - called before the handler method.
     * 
     * Uses javax.servlet.http.HttpServletRequest/Response 
     * (will migrate to jakarta.servlet.* in SB3).
     */
    @Override
    public boolean preHandle(HttpServletRequest request, 
                            HttpServletResponse response, 
                            Object handler) throws Exception {
        
        long startTime = System.currentTimeMillis();
        request.setAttribute(START_TIME_ATTRIBUTE, startTime);
        
        logger.debug("Request started: {} {} from {}", 
                request.getMethod(), 
                request.getRequestURI(),
                request.getRemoteAddr());
        
        // Continue with the handler chain
        return true;
    }

    /**
     * Post-handle - called after the handler method but before view rendering.
     */
    @Override
    public void postHandle(HttpServletRequest request, 
                          HttpServletResponse response, 
                          Object handler, 
                          ModelAndView modelAndView) throws Exception {
        
        logger.debug("Handler completed for: {} {}", 
                request.getMethod(), 
                request.getRequestURI());
    }

    /**
     * After-completion - called after the complete request is finished.
     */
    @Override
    public void afterCompletion(HttpServletRequest request, 
                               HttpServletResponse response, 
                               Object handler, 
                               Exception ex) throws Exception {
        
        Long startTime = (Long) request.getAttribute(START_TIME_ATTRIBUTE);
        
        if (startTime != null) {
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;
            
            logger.info("Request completed: {} {} - Status: {} - Duration: {}ms",
                    request.getMethod(),
                    request.getRequestURI(),
                    response.getStatus(),
                    duration);
        }
        
        if (ex != null) {
            logger.error("Request failed with exception: {} {}", 
                    request.getRequestURI(), 
                    ex.getMessage());
        }
    }
}
