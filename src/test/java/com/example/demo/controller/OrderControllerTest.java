package com.example.demo.controller;

import com.example.demo.entity.Order;
import com.example.demo.entity.OrderStatus;
import com.example.demo.entity.User;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for OrderController.
 * Uses @WebMvcTest for sliced testing.
 */
@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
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
     * Test: Create order successfully - 201 Created.
     */
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void createOrder_Success() throws Exception {
        OrderController.OrderRequest request = new OrderController.OrderRequest();
        request.setUserId(1L);
        request.setProductName("Laptop");
        request.setQuantity(1);
        request.setTotalPrice(new BigDecimal("1299.99"));

        when(orderService.save(eq(1L), any(Order.class))).thenReturn(testOrder);

        mockMvc.perform(post("/api/orders")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.productName", is("Laptop")))
                .andExpect(jsonPath("$.status", is("PENDING")));
    }

    /**
     * Test: Get order by ID - 200 OK.
     */
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void getOrderById_Success() throws Exception {
        when(orderService.findById(1L)).thenReturn(testOrder);

        mockMvc.perform(get("/api/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.productName", is("Laptop")))
                .andExpect(jsonPath("$.quantity", is(1)));
    }

    /**
     * Test: Get order not found - 404.
     */
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void getOrderById_NotFound() throws Exception {
        when(orderService.findById(999L))
                .thenThrow(new ResourceNotFoundException("Order", 999L));

        mockMvc.perform(get("/api/orders/999"))
                .andExpect(status().isNotFound());
    }

    /**
     * Test: List all orders with pagination.
     */
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void getAllOrders_Success() throws Exception {
        Order order2 = new Order();
        order2.setId(2L);
        order2.setUser(testUser);
        order2.setProductName("Mouse");
        order2.setQuantity(2);
        order2.setTotalPrice(new BigDecimal("49.99"));
        order2.setStatus(OrderStatus.COMPLETED);

        List<Order> orders = Arrays.asList(testOrder, order2);
        Page<Order> orderPage = new PageImpl<>(orders);

        when(orderService.findAll(any(Pageable.class))).thenReturn(orderPage);

        mockMvc.perform(get("/api/orders")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].productName", is("Laptop")))
                .andExpect(jsonPath("$.content[1].productName", is("Mouse")));
    }

    /**
     * Test: Filter orders by userId.
     */
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void getOrders_FilterByUserId() throws Exception {
        List<Order> orders = Arrays.asList(testOrder);
        Page<Order> orderPage = new PageImpl<>(orders);

        when(orderService.findByUserId(eq(1L), any(Pageable.class))).thenReturn(orderPage);

        mockMvc.perform(get("/api/orders")
                .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
    }

    /**
     * Test: Filter orders by status.
     */
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void getOrders_FilterByStatus() throws Exception {
        List<Order> orders = Arrays.asList(testOrder);
        Page<Order> orderPage = new PageImpl<>(orders);

        when(orderService.findByStatus(eq(OrderStatus.PENDING), any(Pageable.class)))
                .thenReturn(orderPage);

        mockMvc.perform(get("/api/orders")
                .param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].status", is("PENDING")));
    }

    /**
     * Test: Update order status.
     */
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void updateOrderStatus_Success() throws Exception {
        Order updatedOrder = new Order();
        updatedOrder.setId(1L);
        updatedOrder.setUser(testUser);
        updatedOrder.setProductName("Laptop");
        updatedOrder.setQuantity(1);
        updatedOrder.setTotalPrice(new BigDecimal("1299.99"));
        updatedOrder.setStatus(OrderStatus.COMPLETED);

        when(orderService.updateStatus(1L, OrderStatus.COMPLETED)).thenReturn(updatedOrder);

        mockMvc.perform(put("/api/orders/1/status")
                .with(csrf())
                .param("status", "COMPLETED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("COMPLETED")));
    }

    /**
     * Test: Get order statistics.
     */
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void getOrderStatistics_Success() throws Exception {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalOrders", 5L);
        stats.put("totalSpent", new BigDecimal("500.00"));

        when(orderService.getOrderStatistics(1L)).thenReturn(stats);

        mockMvc.perform(get("/api/orders/statistics/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalOrders", is(5)));
    }

    /**
     * Test: External service check endpoint.
     */
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void checkExternalService_Success() throws Exception {
        Map<String, Object> result = new HashMap<>();
        result.put("service", "external-api");
        result.put("status", "UP");

        when(orderService.verifyExternalService()).thenReturn(result);

        mockMvc.perform(get("/api/orders/external-check"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("UP")));
    }
}
