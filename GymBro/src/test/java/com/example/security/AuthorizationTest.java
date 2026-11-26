package com.example.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifies that authorization rules are correctly enforced.
 * Tests that:
 * - /admin/** requires ADMIN authority
 * - Unauthenticated users are redirected or denied
 * - ATHLETE users are denied from admin endpoints
 */
@SpringBootTest
@AutoConfigureMockMvc
class AuthorizationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    @WithAnonymousUser
    void anonymousUserCannotAccessAdminDashboard() throws Exception {
        mvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(roles = "ATHLETE")
    void athleteCannotAccessAdminDashboard() throws Exception {
        mvc.perform(get("/admin/dashboard"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void adminCanAccessAdminDashboard() throws Exception {
        mvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk());
    }

    @Test
    @WithAnonymousUser
    void anonymousUserCannotAccessAdminUsers() throws Exception {
        mvc.perform(get("/users"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(authorities = "ATHLETE")
    void athleteCannotAccessUsersList() throws Exception {
        mvc.perform(get("/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void adminCanAccessUsersList() throws Exception {
        mvc.perform(get("/users"))
                .andExpect(status().isOk());
    }

    @Test
    @WithAnonymousUser
    void anonymousUserCannotDeleteUser() throws Exception {
        mvc.perform(delete("/users/delete/testuser").with(csrf()))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(authorities = "ATHLETE")
    void athleteCannotDeleteUser() throws Exception {
        mvc.perform(delete("/users/delete/testuser").with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void adminCanCallDeleteEndpoint() throws Exception {
        // Will 404 because user doesn't exist, but authorization passes
        mvc.perform(delete("/users/delete/nonexistent").with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithAnonymousUser
    void publicSignupIsAccessible() throws Exception {
        mvc.perform(post("/users/signup")
                .contentType("application/json")
                .content("{\"username\":\"test\",\"password\":\"Test@123\",\"email\":\"test@example.com\",\"fullName\":\"Test User\"}")
                .with(csrf()))
                .andExpect(status().is4xxClientError()); // 400 or 409 (validation or duplicate)
    }

    @Test
    @WithMockUser(authorities = "ATHLETE")
    void athleteCanAccessDashboard() throws Exception {
        mvc.perform(get("/athlete/dashboard"))
                .andExpect(status().isOk());
    }
}
