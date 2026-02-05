package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.service.UserService;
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

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for UserController.
 * Uses @WebMvcTest for sliced testing of the controller layer.
 */
@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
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
     * Test: Create user successfully - 201 Created.
     */
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void createUser_Success() throws Exception {
        User newUser = new User();
        newUser.setUsername("newuser");
        newUser.setEmail("new@example.com");
        newUser.setPassword("password123");
        newUser.setFullName("New User");

        User savedUser = new User();
        savedUser.setId(2L);
        savedUser.setUsername("newuser");
        savedUser.setEmail("new@example.com");
        savedUser.setFullName("New User");
        savedUser.setCreatedAt(LocalDateTime.now());

        when(userService.save(any(User.class))).thenReturn(savedUser);

        mockMvc.perform(post("/api/users")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newUser)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(2)))
                .andExpect(jsonPath("$.username", is("newuser")))
                .andExpect(jsonPath("$.email", is("new@example.com")));
    }

    /**
     * Test: Create user with invalid data - 400 Bad Request.
     */
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void createUser_ValidationError() throws Exception {
        User invalidUser = new User();
        invalidUser.setUsername("ab"); // Too short
        invalidUser.setEmail("invalid-email"); // Invalid email
        invalidUser.setPassword("123"); // Too short
        invalidUser.setFullName(null); // Required field

        mockMvc.perform(post("/api/users")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidUser)))
                .andExpect(status().isBadRequest());
    }

    /**
     * Test: Get user by ID - 200 OK.
     */
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void getUserById_Success() throws Exception {
        when(userService.findById(1L)).thenReturn(testUser);

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.username", is("testuser")))
                .andExpect(jsonPath("$.email", is("test@example.com")));
    }

    /**
     * Test: Get user by ID not found - 404.
     */
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void getUserById_NotFound() throws Exception {
        when(userService.findById(999L))
                .thenThrow(new ResourceNotFoundException("User", 999L));

        mockMvc.perform(get("/api/users/999"))
                .andExpect(status().isNotFound());
    }

    /**
     * Test: List users with pagination - 200 OK.
     */
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void getAllUsers_WithPagination() throws Exception {
        User user2 = new User();
        user2.setId(2L);
        user2.setUsername("user2");
        user2.setEmail("user2@example.com");
        user2.setFullName("User Two");

        List<User> users = Arrays.asList(testUser, user2);
        Page<User> userPage = new PageImpl<>(users);

        when(userService.findAll(any(Pageable.class))).thenReturn(userPage);

        mockMvc.perform(get("/api/users")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].username", is("testuser")))
                .andExpect(jsonPath("$.content[1].username", is("user2")));
    }

    /**
     * Test: Update user - 200 OK.
     */
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void updateUser_Success() throws Exception {
        User updateData = new User();
        updateData.setEmail("updated@example.com");
        updateData.setFullName("Updated Name");

        User updatedUser = new User();
        updatedUser.setId(1L);
        updatedUser.setUsername("testuser");
        updatedUser.setEmail("updated@example.com");
        updatedUser.setFullName("Updated Name");

        when(userService.update(eq(1L), any(User.class))).thenReturn(updatedUser);

        mockMvc.perform(put("/api/users/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateData)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email", is("updated@example.com")))
                .andExpect(jsonPath("$.fullName", is("Updated Name")));
    }

    /**
     * Test: Delete user as admin - 204 No Content.
     */
    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void deleteUser_AsAdmin_Success() throws Exception {
        doNothing().when(userService).deleteById(1L);

        mockMvc.perform(delete("/api/users/1")
                .with(csrf()))
                .andExpect(status().isNoContent());
    }

    /**
     * Test: Delete user without admin role - 403 Forbidden.
     */
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void deleteUser_WithoutAdminRole_Forbidden() throws Exception {
        mockMvc.perform(delete("/api/users/1")
                .with(csrf()))
                .andExpect(status().isForbidden());
    }

    /**
     * Test: Delete user not found - 404.
     */
    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void deleteUser_NotFound() throws Exception {
        doThrow(new ResourceNotFoundException("User", 999L))
                .when(userService).deleteById(999L);

        mockMvc.perform(delete("/api/users/999")
                .with(csrf()))
                .andExpect(status().isNotFound());
    }

    /**
     * Test: Unauthenticated access - 401 Unauthorized.
     */
    @Test
    void getUsers_Unauthenticated() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized());
    }
}
