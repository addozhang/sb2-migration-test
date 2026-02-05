package com.example.demo.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasKey;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for StreamController.
 * Tests JDK 8 feature showcase endpoints.
 */
@WebMvcTest(StreamController.class)
class StreamControllerTest {

    @Autowired
    private MockMvc mockMvc;

    /**
     * Test: Optional patterns endpoint.
     */
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void demonstrateOptionals_Success() throws Exception {
        mockMvc.perform(get("/api/stream/optionals"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasKey("jdk8Patterns")))
                .andExpect(jsonPath("$", hasKey("jdk21Enhancements")))
                .andExpect(jsonPath("$.jdk8Patterns.orElse").value("default value"))
                .andExpect(jsonPath("$.jdk8Patterns.isPresent").value(true))
                .andExpect(jsonPath("$.notes", containsString("JDK 8 patterns")));
    }

    /**
     * Test: Collection patterns endpoint with default size.
     */
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void demonstrateCollections_DefaultSize() throws Exception {
        mockMvc.perform(get("/api/stream/collections"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasKey("jdk8")))
                .andExpect(jsonPath("$", hasKey("jdk21")))
                .andExpect(jsonPath("$", hasKey("processing")))
                .andExpect(jsonPath("$.jdk8.method", containsString("collect")));
    }

    /**
     * Test: Collection patterns endpoint with custom size.
     */
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void demonstrateCollections_CustomSize() throws Exception {
        mockMvc.perform(get("/api/stream/collections")
                .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jdk8.result.length()").value(5));
    }

    /**
     * Test: Text patterns endpoint.
     */
    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void demonstrateText_Success() throws Exception {
        mockMvc.perform(get("/api/stream/text"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasKey("jdk8")))
                .andExpect(jsonPath("$", hasKey("jdk21")))
                .andExpect(jsonPath("$", hasKey("examples")))
                .andExpect(jsonPath("$.jdk8.repeated", containsString("Ha")))
                .andExpect(jsonPath("$.jdk21.repeat", containsString("repeat")));
    }

    /**
     * Test: Unauthenticated access should fail.
     */
    @Test
    void streamEndpoints_Unauthenticated() throws Exception {
        mockMvc.perform(get("/api/stream/optionals"))
                .andExpect(status().isUnauthorized());
    }
}
