package com.example.demo.repository;

import com.example.demo.entity.Order;
import com.example.demo.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for Order entity.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Find orders by user ID with pagination.
     */
    Page<Order> findByUserId(Long userId, Pageable pageable);

    /**
     * Find orders by status with pagination.
     */
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);

    /**
     * Find orders by user ID and status with pagination.
     */
    Page<Order> findByUserIdAndStatus(Long userId, OrderStatus status, Pageable pageable);

    /**
     * Find all orders for a specific user.
     */
    List<Order> findByUserId(Long userId);

    /**
     * Custom query to find orders with total price greater than a threshold.
     */
    @Query("SELECT o FROM Order o WHERE o.totalPrice > :threshold")
    List<Order> findExpensiveOrders(@Param("threshold") java.math.BigDecimal threshold);

    /**
     * Custom query with user join.
     */
    @Query("SELECT o FROM Order o JOIN FETCH o.user WHERE o.status = :status")
    List<Order> findByStatusWithUser(@Param("status") OrderStatus status);
}
