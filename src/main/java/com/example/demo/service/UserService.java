package com.example.demo.service;

import com.example.demo.entity.User;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service layer for User operations.
 * Uses javax.annotation.PostConstruct and PreDestroy (will migrate to jakarta.* in SB3).
 * Demonstrates JDK 8 patterns.
 */
@Service
@Transactional
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;

    // Constructor injection (recommended pattern)
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Lifecycle callback - PostConstruct.
     * Uses javax.annotation.PostConstruct (will migrate to jakarta.* in SB3).
     */
    @PostConstruct
    public void init() {
        logger.info("UserService initialized");
    }

    /**
     * Lifecycle callback - PreDestroy.
     * Uses javax.annotation.PreDestroy (will migrate to jakarta.* in SB3).
     */
    @PreDestroy
    public void cleanup() {
        logger.info("UserService shutting down");
    }

    /**
     * Find all users with pagination.
     */
    @Transactional(readOnly = true)
    public Page<User> findAll(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    /**
     * Find all users without pagination.
     * Demonstrates JDK 8 Stream.collect(Collectors.toList()) pattern.
     * In JDK 16+, this would use stream().toList().
     */
    @Transactional(readOnly = true)
    public List<User> findAllList() {
        // JDK 8 pattern - using Collectors.toList()
        return userRepository.findAll().stream()
                .collect(Collectors.toList());
    }

    /**
     * Find user by ID.
     * Uses Optional.orElseThrow() pattern (JDK 8 compatible).
     */
    @Transactional(readOnly = true)
    public User findById(Long id) {
        // JDK 8 pattern - Optional.orElseThrow()
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    /**
     * Find user by ID returning Optional.
     */
    @Transactional(readOnly = true)
    public Optional<User> findByIdOptional(Long id) {
        return userRepository.findById(id);
    }

    /**
     * Find user by username.
     * Demonstrates Optional.orElse() pattern (JDK 8).
     */
    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        // JDK 8 pattern - Optional.orElseThrow
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User with username: " + username));
    }

    /**
     * Find user by email.
     */
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Create a new user.
     */
    public User save(User user) {
        logger.debug("Saving user: {}", user.getUsername());
        return userRepository.save(user);
    }

    /**
     * Update an existing user.
     */
    public User update(Long id, User userDetails) {
        User existingUser = findById(id);
        
        // Update fields if provided
        if (userDetails.getEmail() != null) {
            existingUser.setEmail(userDetails.getEmail());
        }
        if (userDetails.getFullName() != null) {
            existingUser.setFullName(userDetails.getFullName());
        }
        if (userDetails.getPassword() != null) {
            existingUser.setPassword(userDetails.getPassword());
        }
        
        return userRepository.save(existingUser);
    }

    /**
     * Delete a user by ID.
     */
    public void deleteById(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User", id);
        }
        userRepository.deleteById(id);
        logger.debug("Deleted user with id: {}", id);
    }

    /**
     * Check if username exists.
     */
    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    /**
     * Check if email exists.
     */
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
}
