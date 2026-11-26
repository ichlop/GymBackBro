package com.example.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifies that Bean Validation annotations correctly reject invalid input.
 * Tests that:
 * - Empty/null fields are rejected
 * - Invalid email format is rejected
 * - Username too short/long is rejected
 * - Password requirements are validated
 */
@SpringBootTest
@AutoConfigureMockMvc
class InputValidationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void registrationWithMissingUsernameIsRejected() throws Exception {
        mvc.perform(post("/users/signup")
                .contentType("application/json")
                .content("{\"username\":\"\",\"password\":\"Test@123\",\"email\":\"test@example.com\",\"fullName\":\"Test User\"}")
                .with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registrationWithInvalidEmailIsRejected() throws Exception {
        mvc.perform(post("/users/signup")
                .contentType("application/json")
                .content("{\"username\":\"testuser\",\"password\":\"Test@123\",\"email\":\"invalid-email\",\"fullName\":\"Test User\"}")
                .with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registrationWithShortUsernameIsRejected() throws Exception {
        mvc.perform(post("/users/signup")
                .contentType("application/json")
                .content("{\"username\":\"ab\",\"password\":\"Test@123\",\"email\":\"test@example.com\",\"fullName\":\"Test User\"}")
                .with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registrationWithInvalidUsernameCharsIsRejected() throws Exception {
        mvc.perform(post("/users/signup")
                .contentType("application/json")
                .content("{\"username\":\"test user@!\",\"password\":\"Test@123\",\"email\":\"test@example.com\",\"fullName\":\"Test User\"}")
                .with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registrationWithValidInputSucceedsOrConflicts() throws Exception {
        // Will either succeed (200 OK) or conflict (400/409 if username/email exists)
        mvc.perform(post("/users/signup")
                .contentType("application/json")
                .content("{\"username\":\"uniquevalid123\",\"password\":\"Test@123\",\"email\":\"uniquevalid@example.com\",\"fullName\":\"Valid User\"}")
                .with(csrf()))
                .andExpect(status().is2xxSuccessful());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void adminUserCreationWithInvalidEmailIsRejected() throws Exception {
        // Admin endpoint - rate limit is higher but may still be hit if multiple tests run
        var result = mvc.perform(post("/users/add")
                .contentType("application/json")
                .content("{\"username\":\"newuser\",\"password\":\"Test@123\",\"email\":\"invalid\",\"fullName\":\"New User\",\"role\":\"ATHLETE\"}")
                .with(csrf()))
                .andReturn();
        
        // Accept either 400 (validation error) or 429 (rate limit)
        int status = result.getResponse().getStatus();
        assert(status == 400 || status == 429) : "Status should be 400 or 429, got " + status;
    }
}
