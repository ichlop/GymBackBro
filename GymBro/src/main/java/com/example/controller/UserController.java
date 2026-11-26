package com.example.controller;

import com.example.DTO.UserDTO;
import com.example.DTO.UserUpdateRequest;
import com.example.configuration.RoleUpdateRequest;
import com.example.model.User;
import com.example.service.AuditService;
import com.example.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

/**
 * REST API for managing application users. All endpoints under this
 * controller require ADMIN authority (see SecurityConfig), except the
 * public self-registration endpoint {@code POST /users/signup}.
 *
 * Responses never expose the raw {@link User} entity (which carries the
 * BCrypt password hash) - everything is mapped to {@link UserDTO} first.
 */
@RestController
@RequestMapping("/users")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    private static final Set<String> ALLOWED_ROLES = Set.of("ADMIN", "ATHLETE");

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** Public self-registration. The role is always forced to ATHLETE. */
    @PostMapping("/signup")
    public ResponseEntity<String> registerUser(@Valid @RequestBody User user) {
        ResponseEntity<String> conflict = checkForConflicts(user);
        if (conflict != null) {
            return conflict;
        }
        userService.registerNewUser(user);
        return ResponseEntity.ok("User registered successfully");
    }

    /** Admin-only creation of a user with an explicit, validated role. */
    @PostMapping("/add")
    public ResponseEntity<String> addAthlete(@Valid @RequestBody User user) {
        log.info("Adding new user: username={}, fullName={}, email={}, role={}", 
                 user.getUsername(), user.getFullName(), user.getEmail(), user.getRole());
        
        ResponseEntity<String> conflict = checkForConflicts(user);
        if (conflict != null) {
            log.warn("Conflict detected: {}", conflict.getBody());
            return conflict;
        }
        if (user.getRole() != null && !ALLOWED_ROLES.contains(user.getRole())) {
            return ResponseEntity.badRequest().body("Invalid role. Allowed values: " + ALLOWED_ROLES);
        }
        User savedUser = userService.createUser(user);
        log.info("User created successfully: id={}", savedUser.getId());
        return ResponseEntity.ok("User registered successfully");
    }

    @GetMapping("/search")
    public ResponseEntity<List<UserDTO>> searchUsers(@RequestParam(required = false) String query) {
        List<UserDTO> results = userService.searchByFullName(query).stream()
                .map(UserDTO::fromUser)
                .toList();
        log.debug("User search for query '{}' returned {} results", query, results.size());
        return ResponseEntity.ok(results);
    }

    @GetMapping
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        List<UserDTO> users = userService.getAllUsers().stream()
                .map(UserDTO::fromUser)
                .toList();
        return ResponseEntity.ok(users);
    }

    @DeleteMapping("/delete/{username}")
    public ResponseEntity<String> deleteUser(@PathVariable String username, HttpServletRequest request) {
        if (!userService.existsByUsername(username)) {
            return ResponseEntity.badRequest().body("User not found");
        }
        userService.deleteUserByUsername(username);
        AuditService.logAdminAction(currentAdmin(), "DELETE_USER", username, request.getRemoteAddr());
        return ResponseEntity.ok("User deleted successfully");
    }

    @PatchMapping("/updateRole/{username}")
    public ResponseEntity<String> updateUserRole(@PathVariable String username,
                                                  @RequestBody RoleUpdateRequest request,
                                                  HttpServletRequest httpRequest) {
        if (request.getRole() == null || !ALLOWED_ROLES.contains(request.getRole())) {
            return ResponseEntity.badRequest().body("Invalid role. Allowed values: " + ALLOWED_ROLES);
        }
        try {
            userService.updateRole(username, request.getRole());
            AuditService.logAdminAction(currentAdmin(), "UPDATE_ROLE",
                    username + " -> " + request.getRole(), httpRequest.getRemoteAddr());
            return ResponseEntity.ok("User role updated successfully");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("User not found");
        }
    }

    /** Admin-only: update an existing athlete/admin's profile fields. */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id,
                                         @Valid @RequestBody UserUpdateRequest request,
                                         HttpServletRequest httpRequest) {
        log.info("Attempting to update user: id={}, fullName={}, email={}, username={}", 
                 id, request.getFullName(), request.getEmail(), request.getUsername());
        
        if (request.getRole() != null && !request.getRole().isBlank()
                && !ALLOWED_ROLES.contains(request.getRole())) {
            log.warn("Invalid role provided: {}", request.getRole());
            return ResponseEntity.badRequest().body("Invalid role. Allowed values: " + ALLOWED_ROLES);
        }
        try {
            User updated = userService.updateUser(id, request.getFullName(), request.getEmail(),
                    request.getUsername(), request.getRole(), request.getPassword());
            
            log.info("User updated successfully: id={}, username={}, email={}", 
                     updated.getId(), updated.getUsername(), updated.getEmail());
            
            AuditService.logAdminAction(currentAdmin(), "UPDATE_USER", updated.getUsername(), httpRequest.getRemoteAddr());
            return ResponseEntity.ok(UserDTO.fromUser(updated));
        } catch (IllegalArgumentException e) {
            log.error("User not found: id={}", id, e);
            return ResponseEntity.status(404).body("User not found");
        } catch (IllegalStateException e) {
            log.warn("State error updating user: {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error updating user: id={}", id, e);
            return ResponseEntity.status(500).body("Error updating user: " + e.getMessage());
        }
    }

    /** Fetch a single user by id, used to pre-fill the admin edit form. */
    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long id) {
        User user = userService.findUserById(id);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(UserDTO.fromUser(user));
    }

    private String currentAdmin() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    @GetMapping("/getByFullName")
    public ResponseEntity<UserDTO> getUserByFullName(@RequestParam String fullName) {
        User user = userService.findUserByFullName(fullName);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(UserDTO.fromUser(user));
    }

    private ResponseEntity<String> checkForConflicts(User user) {
        if (userService.existsByUsername(user.getUsername())) {
            return ResponseEntity.badRequest().body("Username already taken");
        }
        if (userService.existsByEmail(user.getEmail())) {
            return ResponseEntity.badRequest().body("Email already in use");
        }
        return null;
    }
}

