package com.example.service;

import com.example.model.User;
import com.example.repository.MembershipRepository;
import com.example.repository.PasswordResetTokenRepository;
import com.example.repository.ReservationRepository;
import com.example.repository.UsageLogRepository;
import com.example.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Handles all business logic around application users: lookup, registration
 * and role management. Password hashing always goes through the shared,
 * Spring-managed {@link PasswordEncoder} bean so there is a single source of
 * truth for the hashing algorithm/strength used across the application.
 */
@Service
public class UserService {

    private static final String DEFAULT_ROLE = "ATHLETE";
    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ReservationRepository reservationRepository;
    private final MembershipRepository membershipRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final UsageLogRepository usageLogRepository;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                        ReservationRepository reservationRepository,
                        MembershipRepository membershipRepository,
                        PasswordResetTokenRepository passwordResetTokenRepository,
                        UsageLogRepository usageLogRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.reservationRepository = reservationRepository;
        this.membershipRepository = membershipRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.usageLogRepository = usageLogRepository;
    }

    public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(userRepository.findByUsername(username));
    }

    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<User> searchByFullName(String query) {
        if (query == null || query.isBlank()) {
            return getAllUsers();
        }
        return userRepository.findByFullNameStartingWithIgnoreCase(query);
    }

    /**
     * Διαγράφει έναν χρήστη και όλα τα συνδεδεμένα δεδομένα του (κρατήσεις,
     * membership, password reset tokens) για να αποφύγουμε foreign key
     * constraint violations στη βάση δεδομένων.
     */
    @Transactional
    public void deleteUserByUsername(String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            log.warn("Attempted to delete non-existent user: {}", username);
            return;
        }

        log.info("Deleting user {} and all associated data (reservations, membership, usage logs, reset tokens)", username);

        // Διαγράφουμε πρώτα τα usage logs που αναφέρονται στο membership του χρήστη
        // (πρέπει να γίνει πριν τη διαγραφή του membership λόγω foreign key)
        membershipRepository.findByUser(user).ifPresent(usageLogRepository::deleteByMembership);

        // Διαγράφουμε πρώτα όλα τα παιδικά records που αναφέρονται στον χρήστη
        reservationRepository.deleteByUser(user);
        membershipRepository.deleteByUser(user);
        passwordResetTokenRepository.deleteByUser(user);

        // Τώρα μπορούμε να διαγράψουμε τον χρήστη με ασφάλεια
        userRepository.deleteByUsername(username);

        log.info("User {} deleted successfully", username);
    }

    /**
     * Registers a brand-new user. The role is always forced to the default
     * ("ATHLETE") regardless of what the caller supplied, preventing clients
     * from granting themselves elevated privileges via mass assignment.
     */
    public User registerNewUser(User user) {
        user.setRole(DEFAULT_ROLE);
        return createUser(user);
    }

    /**
     * Creates a new user allowing an explicit role to be assigned (used by
     * the admin-only "add athlete/admin" flow). Falls back to the default
     * role when none is supplied.
     */
    public User createUser(User user) {
        log.debug("Creating user: username={}, fullName={}, email={}, role={}", 
                  user.getUsername(), user.getFullName(), user.getEmail(), user.getRole());
        
        if (user.getRole() == null || user.getRole().isBlank()) {
            user.setRole(DEFAULT_ROLE);
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User savedUser = userRepository.save(user);
        log.info("User saved successfully with id={}, role={}", savedUser.getId(), savedUser.getRole());
        return savedUser;
    }

    public User updateRole(String username, String newRole) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new IllegalArgumentException("User not found: " + username);
        }
        user.setRole(newRole);
        return userRepository.save(user);
    }

    /**
     * Updates an existing user's profile fields (full name, email, username,
     * role, and optionally password). Used by the admin "Edit Athlete" UI.
     * Throws {@link IllegalArgumentException} for not-found users and
     * {@link IllegalStateException} for username/email conflicts with a
     * different existing user.
     */
    public User updateUser(Long id, String fullName, String email, String username,
                            String role, String rawPassword) {
        log.info("updateUser called: id={}, fullName={}, email={}, username={}, role={}, hasPassword={}",
                 id, fullName, email, username, role, rawPassword != null && !rawPassword.isBlank());
        
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
        
        log.info("User found: id={}, currentUsername={}", user.getId(), user.getUsername());

        if (!user.getUsername().equals(username) && userRepository.existsByUsername(username)) {
            log.warn("Username already taken: {}", username);
            throw new IllegalStateException("Username already taken");
        }
        if (!user.getEmail().equals(email) && userRepository.existsByEmail(email)) {
            log.warn("Email already in use: {}", email);
            throw new IllegalStateException("Email already in use");
        }

        log.info("Updating user fields...");
        user.setFullName(fullName);
        user.setEmail(email);
        user.setUsername(username);
        if (role != null && !role.isBlank()) {
            log.info("Updating role to: {}", role);
            user.setRole(role);
        }
        if (rawPassword != null && !rawPassword.isBlank()) {
            log.info("Updating password...");
            user.setPassword(passwordEncoder.encode(rawPassword));
        }

        log.info("Saving user to database...");
        User saved = userRepository.save(user);
        log.info("✓ User updated successfully: id={}, username={}, email={}", 
                 saved.getId(), saved.getUsername(), saved.getEmail());
        return saved;
    }

    public User findUserByFullName(String fullName) {
        List<User> users = userRepository.findByFullName(fullName);
        if (users == null || users.isEmpty()) {
            return null;
        }
        // Επιστρέφουμε τον πρώτο αν υπάρχουν πολλοί με το ίδιο όνομα
        return users.get(0);
    }

    public User findUserById(Long userId) {
        return userRepository.findById(userId).orElse(null);
    }

    public Optional<User> getCurrentUser() {
        // This would be implemented with Spring Security context
        // For now, returning empty
        return Optional.empty();
    }
}
