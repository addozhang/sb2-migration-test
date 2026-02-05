package com.example.demo.controller;

import com.example.demo.entity.Order;
import com.example.demo.entity.OrderStatus;
import com.example.demo.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Map;

/**
 * REST controller for Order operations.
 * Demonstrates pagination and filtering.
 * Uses javax.servlet.* and javax.validation.* (will migrate to jakarta.* in SB3).
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    private final OrderService orderService;

    // Constructor injection
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * Create a new order.
     * POST /api/orders
     */
    @PostMapping
    public ResponseEntity<Order> createOrder(
            @Valid @RequestBody OrderRequest orderRequest,
            HttpServletRequest request) {
        
        logger.debug("Creating order for user: {} from IP: {}", 
                orderRequest.getUserId(), request.getRemoteAddr());
        
        Order order = new Order();
        order.setProductName(orderRequest.getProductName());
        order.setQuantity(orderRequest.getQuantity());
        order.setTotalPrice(orderRequest.getTotalPrice());
        
        Order savedOrder = orderService.save(orderRequest.getUserId(), order);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedOrder);
    }

    /**
     * Get all orders with pagination and optional filtering.
     * GET /api/orders?page=0&size=20&userId=1&status=PENDING
     */
    @GetMapping
    public ResponseEntity<Page<Order>> getAllOrders(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) OrderStatus status,
            Pageable pageable) {
        
        logger.debug("Getting orders - userId: {}, status: {}, page: {}", 
                userId, status, pageable.getPageNumber());
        
        Page<Order> orders;
        
        if (userId != null && status != null) {
            orders = orderService.findByUserIdAndStatus(userId, status, pageable);
        } else if (userId != null) {
            orders = orderService.findByUserId(userId, pageable);
        } else if (status != null) {
            orders = orderService.findByStatus(status, pageable);
        } else {
            orders = orderService.findAll(pageable);
        }
        
        return ResponseEntity.ok(orders);
    }

    /**
     * Get order by ID.
     * GET /api/orders/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        logger.debug("Getting order by id: {}", id);
        Order order = orderService.findById(id);
        return ResponseEntity.ok(order);
    }

    /**
     * Update order status.
     * PUT /api/orders/{id}/status
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<Order> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam OrderStatus status) {
        
        logger.debug("Updating order {} status to: {}", id, status);
        Order updatedOrder = orderService.updateStatus(id, status);
        return ResponseEntity.ok(updatedOrder);
    }

    /**
     * Get order statistics for a user.
     * GET /api/orders/statistics/{userId}
     */
    @GetMapping("/statistics/{userId}")
    public ResponseEntity<Map<String, Object>> getOrderStatistics(@PathVariable Long userId) {
        logger.debug("Getting order statistics for user: {}", userId);
        Map<String, Object> stats = orderService.getOrderStatistics(userId);
        return ResponseEntity.ok(stats);
    }

    /**
     * Check external service status using RestTemplate.
     * GET /api/orders/external-check
     */
    @GetMapping("/external-check")
    public ResponseEntity<Map<String, Object>> checkExternalService() {
        logger.debug("Checking external service");
        Map<String, Object> result = orderService.verifyExternalService();
        return ResponseEntity.ok(result);
    }

    /**
     * Request DTO for creating orders.
     * Inner class to handle userId in request body.
     */
    public static class OrderRequest {
        private Long userId;
        private String productName;
        private int quantity;
        private java.math.BigDecimal totalPrice;

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public String getProductName() {
            return productName;
        }

        public void setProductName(String productName) {
            this.productName = productName;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public java.math.BigDecimal getTotalPrice() {
            return totalPrice;
        }

        public void setTotalPrice(java.math.BigDecimal totalPrice) {
            this.totalPrice = totalPrice;
        }
    }
}
