package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * REST controller for User operations.
 * Uses javax.servlet.http.HttpServletRequest (will migrate to jakarta.* in SB3).
 * Uses javax.validation.Valid (will migrate to jakarta.* in SB3).
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    // Constructor injection
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Create a new user.
     * POST /api/users
     * 
     * Uses @Valid for validation (javax.validation in SB2, jakarta.validation in SB3).
     */
    @PostMapping
    public ResponseEntity<User> createUser(
            @Valid @RequestBody User user,
            HttpServletRequest request) {
        
        logger.debug("Creating user: {} from IP: {}", 
                user.getUsername(), request.getRemoteAddr());
        
        User savedUser = userService.save(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedUser);
    }

    /**
     * Get all users with pagination.
     * GET /api/users?page=0&size=20&sort=username,asc
     */
    @GetMapping
    public ResponseEntity<Page<User>> getAllUsers(Pageable pageable) {
        logger.debug("Getting users page: {}, size: {}", 
                pageable.getPageNumber(), pageable.getPageSize());
        
        Page<User> users = userService.findAll(pageable);
        return ResponseEntity.ok(users);
    }

    /**
     * Get user by ID.
     * GET /api/users/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        logger.debug("Getting user by id: {}", id);
        User user = userService.findById(id);
        return ResponseEntity.ok(user);
    }

    /**
     * Update user.
     * PUT /api/users/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(
            @PathVariable Long id,
            @RequestBody User userDetails,
            HttpServletRequest request) {
        
        logger.debug("Updating user: {} from IP: {}", id, request.getRemoteAddr());
        User updatedUser = userService.update(id, userDetails);
        return ResponseEntity.ok(updatedUser);
    }

    /**
     * Delete user (secured - requires ADMIN role).
     * DELETE /api/users/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable Long id,
            HttpServletRequest request) {
        
        logger.debug("Deleting user: {} from IP: {}", id, request.getRemoteAddr());
        userService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
