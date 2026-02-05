package com.example.demo.service;

import com.example.demo.entity.User;
import com.example.demo.exception.ResourceNotFoundException;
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

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for UserService.
 * Uses Mockito to mock the repository layer.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setPassword("password123");
        testUser.setFullName("Test User");
        testUser.setCreatedAt(LocalDateTime.now());
    }

    /**
     * Test: Find all users with pagination.
     */
    @Test
    void findAll_WithPagination_ReturnsPage() {
        User user2 = new User();
        user2.setId(2L);
        user2.setUsername("user2");

        List<User> users = Arrays.asList(testUser, user2);
        Page<User> userPage = new PageImpl<>(users);
        Pageable pageable = PageRequest.of(0, 10);

        when(userRepository.findAll(pageable)).thenReturn(userPage);

        Page<User> result = userService.findAll(pageable);

        assertEquals(2, result.getContent().size());
        verify(userRepository, times(1)).findAll(pageable);
    }

    /**
     * Test: Find user by ID - success.
     */
    @Test
    void findById_Exists_ReturnsUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        User result = userService.findById(1L);

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        verify(userRepository, times(1)).findById(1L);
    }

    /**
     * Test: Find user by ID - not found throws exception.
     */
    @Test
    void findById_NotExists_ThrowsException() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            userService.findById(999L);
        });
    }

    /**
     * Test: Find user by ID returning Optional.
     */
    @Test
    void findByIdOptional_Exists_ReturnsOptionalWithUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        Optional<User> result = userService.findByIdOptional(1L);

        assertTrue(result.isPresent());
        assertEquals("testuser", result.get().getUsername());
    }

    /**
     * Test: Find user by ID returning empty Optional.
     */
    @Test
    void findByIdOptional_NotExists_ReturnsEmptyOptional() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<User> result = userService.findByIdOptional(999L);

        assertFalse(result.isPresent());
    }

    /**
     * Test: Find user by username.
     */
    @Test
    void findByUsername_Exists_ReturnsUser() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        User result = userService.findByUsername("testuser");

        assertEquals("testuser", result.getUsername());
    }

    /**
     * Test: Find user by username - not found.
     */
    @Test
    void findByUsername_NotExists_ThrowsException() {
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            userService.findByUsername("nonexistent");
        });
    }

    /**
     * Test: Save user.
     */
    @Test
    void save_ValidUser_ReturnsSavedUser() {
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        User result = userService.save(testUser);

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        verify(userRepository, times(1)).save(testUser);
    }

    /**
     * Test: Update user - success.
     */
    @Test
    void update_ExistingUser_ReturnsUpdatedUser() {
        User updateDetails = new User();
        updateDetails.setEmail("updated@example.com");
        updateDetails.setFullName("Updated Name");

        User updatedUser = new User();
        updatedUser.setId(1L);
        updatedUser.setUsername("testuser");
        updatedUser.setEmail("updated@example.com");
        updatedUser.setFullName("Updated Name");

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(updatedUser);

        User result = userService.update(1L, updateDetails);

        assertEquals("updated@example.com", result.getEmail());
        assertEquals("Updated Name", result.getFullName());
    }

    /**
     * Test: Update user - not found.
     */
    @Test
    void update_NonExistingUser_ThrowsException() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            userService.update(999L, new User());
        });
    }

    /**
     * Test: Delete user - success.
     */
    @Test
    void deleteById_ExistingUser_DeletesUser() {
        when(userRepository.existsById(1L)).thenReturn(true);

        userService.deleteById(1L);

        verify(userRepository, times(1)).deleteById(1L);
    }

    /**
     * Test: Delete user - not found.
     */
    @Test
    void deleteById_NonExistingUser_ThrowsException() {
        when(userRepository.existsById(999L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> {
            userService.deleteById(999L);
        });

        verify(userRepository, never()).deleteById(999L);
    }

    /**
     * Test: Check username exists.
     */
    @Test
    void existsByUsername_Exists_ReturnsTrue() {
        when(userRepository.existsByUsername("testuser")).thenReturn(true);

        assertTrue(userService.existsByUsername("testuser"));
    }

    /**
     * Test: Check username does not exist.
     */
    @Test
    void existsByUsername_NotExists_ReturnsFalse() {
        when(userRepository.existsByUsername("nonexistent")).thenReturn(false);

        assertFalse(userService.existsByUsername("nonexistent"));
    }

    /**
     * Test: Find all as list - demonstrates JDK 8 Collectors.toList() pattern.
     */
    @Test
    void findAllList_ReturnsListOfUsers() {
        List<User> users = Arrays.asList(testUser);
        when(userRepository.findAll()).thenReturn(users);

        List<User> result = userService.findAllList();

        assertEquals(1, result.size());
        assertEquals("testuser", result.get(0).getUsername());
    }
}
