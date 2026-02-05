package com.example.demo.service;

import com.example.demo.entity.Order;
import com.example.demo.entity.OrderStatus;
import com.example.demo.entity.User;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for OrderService.
 * Uses Mockito to mock dependencies.
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private OrderService orderService;

    private User testUser;
    private Order testOrder;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setFullName("Test User");

        testOrder = new Order();
        testOrder.setId(1L);
        testOrder.setUser(testUser);
        testOrder.setProductName("Laptop");
        testOrder.setQuantity(1);
        testOrder.setTotalPrice(new BigDecimal("1299.99"));
        testOrder.setStatus(OrderStatus.PENDING);
        testOrder.setCreatedAt(LocalDateTime.now());
    }

    /**
     * Test: Find all orders with pagination.
     */
    @Test
    void findAll_WithPagination_ReturnsPage() {
        List<Order> orders = Arrays.asList(testOrder);
        Page<Order> orderPage = new PageImpl<>(orders);
        Pageable pageable = PageRequest.of(0, 10);

        when(orderRepository.findAll(pageable)).thenReturn(orderPage);

        Page<Order> result = orderService.findAll(pageable);

        assertEquals(1, result.getContent().size());
        verify(orderRepository, times(1)).findAll(pageable);
    }

    /**
     * Test: Find orders by user ID.
     */
    @Test
    void findByUserId_ReturnsOrders() {
        List<Order> orders = Arrays.asList(testOrder);
        Page<Order> orderPage = new PageImpl<>(orders);
        Pageable pageable = PageRequest.of(0, 10);

        when(orderRepository.findByUserId(1L, pageable)).thenReturn(orderPage);

        Page<Order> result = orderService.findByUserId(1L, pageable);

        assertEquals(1, result.getContent().size());
    }

    /**
     * Test: Find orders by status.
     */
    @Test
    void findByStatus_ReturnsFilteredOrders() {
        List<Order> orders = Arrays.asList(testOrder);
        Page<Order> orderPage = new PageImpl<>(orders);
        Pageable pageable = PageRequest.of(0, 10);

        when(orderRepository.findByStatus(OrderStatus.PENDING, pageable)).thenReturn(orderPage);

        Page<Order> result = orderService.findByStatus(OrderStatus.PENDING, pageable);

        assertEquals(1, result.getContent().size());
        assertEquals(OrderStatus.PENDING, result.getContent().get(0).getStatus());
    }

    /**
     * Test: Find order by ID - success.
     */
    @Test
    void findById_Exists_ReturnsOrder() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));

        Order result = orderService.findById(1L);

        assertNotNull(result);
        assertEquals("Laptop", result.getProductName());
    }

    /**
     * Test: Find order by ID - not found.
     */
    @Test
    void findById_NotExists_ThrowsException() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            orderService.findById(999L);
        });
    }

    /**
     * Test: Save order - success.
     */
    @Test
    void save_ValidOrder_ReturnsSavedOrder() {
        Order newOrder = new Order();
        newOrder.setProductName("Mouse");
        newOrder.setQuantity(2);
        newOrder.setTotalPrice(new BigDecimal("49.99"));

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        Order result = orderService.save(1L, newOrder);

        assertNotNull(result);
        assertEquals(OrderStatus.PENDING, result.getStatus());
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    /**
     * Test: Save order - user not found.
     */
    @Test
    void save_UserNotFound_ThrowsException() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            orderService.save(999L, new Order());
        });
    }

    /**
     * Test: Update order status.
     */
    @Test
    void updateStatus_Success() {
        Order completedOrder = new Order();
        completedOrder.setId(1L);
        completedOrder.setStatus(OrderStatus.COMPLETED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(completedOrder);

        Order result = orderService.updateStatus(1L, OrderStatus.COMPLETED);

        assertEquals(OrderStatus.COMPLETED, result.getStatus());
    }

    /**
     * Test: Find expensive orders - demonstrates JDK 8 stream filtering.
     */
    @Test
    void findExpensiveOrders_FiltersCorrectly() {
        Order expensiveOrder = new Order();
        expensiveOrder.setId(1L);
        expensiveOrder.setTotalPrice(new BigDecimal("500.00"));
        expensiveOrder.setStatus(OrderStatus.PENDING);

        Order cancelledOrder = new Order();
        cancelledOrder.setId(2L);
        cancelledOrder.setTotalPrice(new BigDecimal("600.00"));
        cancelledOrder.setStatus(OrderStatus.CANCELLED);

        List<Order> orders = Arrays.asList(expensiveOrder, cancelledOrder);
        BigDecimal threshold = new BigDecimal("100.00");

        when(orderRepository.findExpensiveOrders(threshold)).thenReturn(orders);

        List<Order> result = orderService.findExpensiveOrders(threshold);

        // Should filter out cancelled orders using stream
        assertEquals(1, result.size());
        assertEquals(OrderStatus.PENDING, result.get(0).getStatus());
    }

    /**
     * Test: Get order statistics.
     */
    @Test
    void getOrderStatistics_ReturnsCorrectStats() {
        Order order1 = new Order();
        order1.setId(1L);
        order1.setTotalPrice(new BigDecimal("100.00"));
        order1.setStatus(OrderStatus.PENDING);
        order1.setProductName("Item1");

        Order order2 = new Order();
        order2.setId(2L);
        order2.setTotalPrice(new BigDecimal("200.00"));
        order2.setStatus(OrderStatus.COMPLETED);
        order2.setProductName("Item2");

        List<Order> orders = Arrays.asList(order1, order2);

        when(orderRepository.findByUserId(1L)).thenReturn(orders);

        Map<String, Object> stats = orderService.getOrderStatistics(1L);

        assertEquals(2L, stats.get("totalOrders"));
        assertEquals(new BigDecimal("300.00"), stats.get("totalSpent"));
        assertNotNull(stats.get("ordersByStatus"));
        assertNotNull(stats.get("pendingProducts"));
    }

    /**
     * Test: Verify external service - RestTemplate usage.
     */
    @Test
    void verifyExternalService_Success() {
        @SuppressWarnings("unchecked")
        Map<String, Object> mockResponse = new HashMap<>();
        mockResponse.put("status", "ok");
        
        when(restTemplate.getForObject(any(String.class), eq(Map.class)))
                .thenReturn(mockResponse);

        Map<String, Object> result = orderService.verifyExternalService();

        assertEquals("UP", result.get("status"));
        assertTrue((Boolean) result.get("responseReceived"));
    }

    /**
     * Test: Verify external service - failure.
     */
    @Test
    void verifyExternalService_Failure() {
        when(restTemplate.getForObject(any(String.class), eq(Map.class)))
                .thenThrow(new RuntimeException("Connection failed"));

        Map<String, Object> result = orderService.verifyExternalService();

        assertEquals("DOWN", result.get("status"));
        assertNotNull(result.get("error"));
    }
}
