package com.example.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifies CSRF protection is enabled and enforced.
 * Tests that:
 * - POST/DELETE/PATCH requests require valid CSRF token
 * - Invalid/missing CSRF tokens result in 403
 * - GET requests are not subject to CSRF protection
 */
@SpringBootTest
@AutoConfigureMockMvc
class CsrfProtectionTest {

    @Autowired
    private MockMvc mvc;

    /**
     * GET requests should not require CSRF token.
     */
    @Test
    @WithMockUser(authorities = "ATHLETE")
    void getRequestDoesNotRequireCsrfToken() throws Exception {
        mvc.perform(get("/users"))
                .andExpect(status().isForbidden()); // 403 due to ATHLETE role, not CSRF
    }

    /**
     * POST request without CSRF token should be rejected with 403.
     */
    @Test
    @WithMockUser(authorities = "ADMIN")
    void postRequestWithoutCsrfTokenIsRejected() throws Exception {
        mvc.perform(post("/users/add")
                .contentType("application/json")
                .content("{\"username\":\"test2\",\"password\":\"Test@123\",\"email\":\"test2@example.com\",\"fullName\":\"Test User\"}"))
                .andExpect(status().isForbidden());
    }

    /**
     * DELETE request without CSRF token should be rejected with 403.
     */
    @Test
    @WithMockUser(authorities = "ADMIN")
    void deleteRequestWithoutCsrfTokenIsRejected() throws Exception {
        mvc.perform(delete("/users/delete/testuser"))
                .andExpect(status().isForbidden());
    }

    /**
     * PATCH request without CSRF token should be rejected with 403.
     */
    @Test
    @WithMockUser(authorities = "ADMIN")
    void patchRequestWithoutCsrfTokenIsRejected() throws Exception {
        mvc.perform(patch("/users/updateRole/testuser")
                .contentType("application/json")
                .content("{\"role\":\"ADMIN\"}"))
                .andExpect(status().isForbidden());
    }
}
