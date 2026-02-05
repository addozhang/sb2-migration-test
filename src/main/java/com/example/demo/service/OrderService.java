package com.example.demo.service;

import com.example.demo.entity.Order;
import com.example.demo.entity.OrderStatus;
import com.example.demo.entity.User;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import jakarta.annotation.PreDestroy;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service layer for Order operations.
 * Uses RestTemplate for external API calls (legacy pattern, WebClient preferred in SB3).
 * Uses javax.annotation.PreDestroy (will migrate to jakarta.* in SB3).
 */
@Service
@Transactional
public class OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final RestTemplate restTemplate;

    // Constructor injection
    public OrderService(OrderRepository orderRepository, 
                       UserRepository userRepository,
                       RestTemplate restTemplate) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.restTemplate = restTemplate;
    }

    /**
     * Lifecycle callback - PreDestroy.
     * Uses javax.annotation.PreDestroy (will migrate to jakarta.* in SB3).
     */
    @PreDestroy
    public void cleanup() {
        logger.info("OrderService shutting down");
    }

    /**
     * Find all orders with pagination.
     */
    @Transactional(readOnly = true)
    public Page<Order> findAll(Pageable pageable) {
        return orderRepository.findAll(pageable);
    }

    /**
     * Find orders by user ID with pagination.
     */
    @Transactional(readOnly = true)
    public Page<Order> findByUserId(Long userId, Pageable pageable) {
        return orderRepository.findByUserId(userId, pageable);
    }

    /**
     * Find orders by status with pagination.
     */
    @Transactional(readOnly = true)
    public Page<Order> findByStatus(OrderStatus status, Pageable pageable) {
        return orderRepository.findByStatus(status, pageable);
    }

    /**
     * Find orders by user ID and status with pagination.
     */
    @Transactional(readOnly = true)
    public Page<Order> findByUserIdAndStatus(Long userId, OrderStatus status, Pageable pageable) {
        return orderRepository.findByUserIdAndStatus(userId, status, pageable);
    }

    /**
     * Find order by ID.
     */
    @Transactional(readOnly = true)
    public Order findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));
    }

    /**
     * Find order by ID returning Optional.
     */
    @Transactional(readOnly = true)
    public Optional<Order> findByIdOptional(Long id) {
        return orderRepository.findById(id);
    }

    /**
     * Create a new order.
     * Demonstrates JDK 8 Stream patterns.
     */
    public Order save(Long userId, Order order) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);
        
        logger.debug("Creating order for user: {}", user.getUsername());
        return orderRepository.save(order);
    }

    /**
     * Update order status.
     */
    public Order updateStatus(Long id, OrderStatus status) {
        Order order = findById(id);
        order.setStatus(status);
        return orderRepository.save(order);
    }

    /**
     * Find expensive orders using custom query.
     * Demonstrates JDK 8 Stream.collect(Collectors.toList()) pattern.
     */
    @Transactional(readOnly = true)
    public List<Order> findExpensiveOrders(BigDecimal threshold) {
        // JDK 8 pattern - using stream operations
        return orderRepository.findExpensiveOrders(threshold).stream()
                .filter(order -> order.getStatus() != OrderStatus.CANCELLED)
                .collect(Collectors.toList());
    }

    /**
     * Get order statistics for a user.
     * Demonstrates JDK 8 Stream patterns.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getOrderStatistics(Long userId) {
        List<Order> userOrders = orderRepository.findByUserId(userId);
        
        // JDK 8 patterns for stream processing
        Map<String, Object> stats = new HashMap<>();
        
        // Count using stream
        long totalOrders = userOrders.stream().count();
        stats.put("totalOrders", totalOrders);
        
        // Sum using reduce (JDK 8 pattern)
        BigDecimal totalSpent = userOrders.stream()
                .map(Order::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalSpent", totalSpent);
        
        // Group by status using Collectors.groupingBy (JDK 8)
        Map<OrderStatus, Long> ordersByStatus = userOrders.stream()
                .collect(Collectors.groupingBy(Order::getStatus, Collectors.counting()));
        stats.put("ordersByStatus", ordersByStatus);
        
        // Filter and collect (JDK 8 pattern - not using toList())
        List<String> pendingProducts = userOrders.stream()
                .filter(o -> o.getStatus() == OrderStatus.PENDING)
                .map(Order::getProductName)
                .collect(Collectors.toList());
        stats.put("pendingProducts", pendingProducts);
        
        return stats;
    }

    /**
     * Verify external service availability using RestTemplate.
     * RestTemplate is the legacy approach - WebClient is preferred in SB3.
     */
    public Map<String, Object> verifyExternalService() {
        Map<String, Object> result = new HashMap<>();
        result.put("service", "external-api");
        
        try {
            // Example of using RestTemplate (would use WebClient in SB3)
            // Note: This URL won't actually work, just demonstrating RestTemplate usage
            String healthUrl = "https://httpbin.org/get";
            
            // RestTemplate.getForObject is the legacy pattern
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(healthUrl, Map.class);
            
            result.put("status", "UP");
            result.put("responseReceived", response != null);
        } catch (Exception e) {
            logger.warn("External service check failed: {}", e.getMessage());
            result.put("status", "DOWN");
            result.put("error", e.getMessage());
        }
        
        return result;
    }
}
