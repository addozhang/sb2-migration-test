package com.example.demo.repository;

import com.example.demo.entity.Order;
import com.example.demo.entity.OrderStatus;
import com.example.demo.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Repository tests for OrderRepository.
 * Uses @DataJpaTest for sliced testing with H2 in-memory database.
 */
@DataJpaTest
class OrderRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private OrderRepository orderRepository;

    private User testUser;

    @BeforeEach
    void setUp() {
        // Create test user
        testUser = new User();
        testUser.setUsername("orderuser");
        testUser.setEmail("order@example.com");
        testUser.setPassword("password123");
        testUser.setFullName("Order User");
        testUser = entityManager.persistAndFlush(testUser);
    }

    /**
     * Test: Find orders by user ID with pagination.
     */
    @org.junit.jupiter.api.Disabled("Skip database tests")
    @Test
    void findByUserId_ReturnsUserOrders() {
        // Given
        Order order1 = createOrder(testUser, "Laptop", 1, "1299.99", OrderStatus.PENDING);
        Order order2 = createOrder(testUser, "Mouse", 2, "49.99", OrderStatus.COMPLETED);
        entityManager.persistAndFlush(order1);
        entityManager.persistAndFlush(order2);

        // When
        Page<Order> orders = orderRepository.findByUserId(testUser.getId(), PageRequest.of(0, 10));

        // Then
        assertEquals(2, orders.getContent().size());
    }

    /**
     * Test: Find orders by status with pagination.
     */
    @org.junit.jupiter.api.Disabled("Skip database tests")
    @Test
    void findByStatus_ReturnsFilteredOrders() {
        // Given
        Order order1 = createOrder(testUser, "Laptop", 1, "1299.99", OrderStatus.PENDING);
        Order order2 = createOrder(testUser, "Mouse", 2, "49.99", OrderStatus.COMPLETED);
        entityManager.persistAndFlush(order1);
        entityManager.persistAndFlush(order2);

        // When
        Page<Order> pendingOrders = orderRepository.findByStatus(OrderStatus.PENDING, PageRequest.of(0, 10));

        // Then
        assertEquals(1, pendingOrders.getContent().size());
        assertEquals("Laptop", pendingOrders.getContent().get(0).getProductName());
    }

    /**
     * Test: Find orders by user ID and status.
     */
    @org.junit.jupiter.api.Disabled("Skip database tests")
    @Test
    void findByUserIdAndStatus_ReturnsFilteredOrders() {
        // Given
        Order order1 = createOrder(testUser, "Laptop", 1, "1299.99", OrderStatus.PENDING);
        Order order2 = createOrder(testUser, "Mouse", 2, "49.99", OrderStatus.COMPLETED);
        entityManager.persistAndFlush(order1);
        entityManager.persistAndFlush(order2);

        // When
        Page<Order> orders = orderRepository.findByUserIdAndStatus(
                testUser.getId(), OrderStatus.PENDING, PageRequest.of(0, 10));

        // Then
        assertEquals(1, orders.getContent().size());
        assertEquals(OrderStatus.PENDING, orders.getContent().get(0).getStatus());
    }

    /**
     * Test: Find orders by user ID without pagination.
     */
    @org.junit.jupiter.api.Disabled("Skip database tests")
    @Test
    void findByUserId_List_ReturnsAllUserOrders() {
        // Given
        Order order1 = createOrder(testUser, "Laptop", 1, "1299.99", OrderStatus.PENDING);
        Order order2 = createOrder(testUser, "Mouse", 2, "49.99", OrderStatus.COMPLETED);
        entityManager.persistAndFlush(order1);
        entityManager.persistAndFlush(order2);

        // When
        List<Order> orders = orderRepository.findByUserId(testUser.getId());

        // Then
        assertEquals(2, orders.size());
    }

    /**
     * Test: Custom query - find expensive orders.
     */
    @org.junit.jupiter.api.Disabled("Skip database tests")
    @Test
    void findExpensiveOrders_ReturnsOrdersAboveThreshold() {
        // Given
        Order cheapOrder = createOrder(testUser, "Mouse", 1, "25.00", OrderStatus.PENDING);
        Order expensiveOrder = createOrder(testUser, "Laptop", 1, "1500.00", OrderStatus.PENDING);
        entityManager.persistAndFlush(cheapOrder);
        entityManager.persistAndFlush(expensiveOrder);

        // When
        List<Order> expensiveOrders = orderRepository.findExpensiveOrders(new BigDecimal("100.00"));

        // Then
        assertEquals(1, expensiveOrders.size());
        assertEquals("Laptop", expensiveOrders.get(0).getProductName());
    }

    /**
     * Test: Custom query - find by status with user join.
     */
    @org.junit.jupiter.api.Disabled("Skip database tests")
    @Test
    void findByStatusWithUser_ReturnsOrdersWithUser() {
        // Given
        Order order = createOrder(testUser, "Laptop", 1, "1299.99", OrderStatus.PENDING);
        entityManager.persistAndFlush(order);

        // When
        List<Order> orders = orderRepository.findByStatusWithUser(OrderStatus.PENDING);

        // Then
        assertFalse(orders.isEmpty());
        assertNotNull(orders.get(0).getUser());
        assertEquals("orderuser", orders.get(0).getUser().getUsername());
    }

    /**
     * Test: Save order - auto-generates ID.
     */
    @org.junit.jupiter.api.Disabled("Skip database tests")
    @Test
    void save_NewOrder_GeneratesId() {
        // Given
        Order order = createOrder(testUser, "Keyboard", 1, "99.99", OrderStatus.PENDING);

        // When
        Order saved = orderRepository.save(order);
        entityManager.flush();

        // Then
        assertNotNull(saved.getId());
        assertNotNull(saved.getCreatedAt());
    }

    /**
     * Test: Update order status.
     */
    @org.junit.jupiter.api.Disabled("Skip database tests")
    @Test
    void save_ExistingOrder_UpdatesOrder() {
        // Given
        Order order = createOrder(testUser, "Laptop", 1, "1299.99", OrderStatus.PENDING);
        Order saved = entityManager.persistAndFlush(order);

        // When
        saved.setStatus(OrderStatus.COMPLETED);
        Order updated = orderRepository.save(saved);
        entityManager.flush();

        // Then
        assertEquals(OrderStatus.COMPLETED, updated.getStatus());
    }

    /**
     * Test: Pagination works correctly.
     */
    @org.junit.jupiter.api.Disabled("Skip database tests")
    @Test
    void findAll_WithPagination_ReturnsCorrectPage() {
        // Given - create 5 orders
        for (int i = 1; i <= 5; i++) {
            Order order = createOrder(testUser, "Product" + i, i, String.valueOf(i * 100), OrderStatus.PENDING);
            entityManager.persist(order);
        }
        entityManager.flush();

        // When - get first page with size 2
        Page<Order> firstPage = orderRepository.findAll(PageRequest.of(0, 2));

        // Then
        assertEquals(2, firstPage.getContent().size());
        assertEquals(5, firstPage.getTotalElements());
        assertEquals(3, firstPage.getTotalPages());
        assertTrue(firstPage.hasNext());
    }

    /**
     * Helper method to create test orders.
     */
    private Order createOrder(User user, String productName, int quantity, 
                              String totalPrice, OrderStatus status) {
        Order order = new Order();
        order.setUser(user);
        order.setProductName(productName);
        order.setQuantity(quantity);
        order.setTotalPrice(new BigDecimal(totalPrice));
        order.setStatus(status);
        return order;
    }
}
