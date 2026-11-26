package com.example.service;

import com.example.model.PasswordResetToken;
import com.example.model.User;
import com.example.repository.PasswordResetTokenRepository;
import com.example.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;

/**
 * Service υπεύθυνο για τη διαχείριση της επαναφοράς κωδικού πρόσβασης:
 * δημιουργία token, αποστολή email, επικύρωση token, και αλλαγή κωδικού.
 */
@Service
public class PasswordResetService {

    private static final Logger log = LoggerFactory.getLogger(PasswordResetService.class);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    public PasswordResetService(UserRepository userRepository,
                                 PasswordResetTokenRepository tokenRepository,
                                 EmailService emailService,
                                 PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Ξεκινά τη διαδικασία επαναφοράς κωδικού: δημιουργεί token και στέλνει email.
     * Για λόγους ασφαλείας, δεν αποκαλύπτει αν το email υπάρχει ή όχι στο σύστημα -
     * απλά επιστρέφει επιτυχία πάντα, αλλά στέλνει email μόνο αν ο χρήστης υπάρχει.
     */
    @Transactional
    public void initiatePasswordReset(String email) {
        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty()) {
            log.info("Password reset requested for non-existent email: {}", email);
            // Δεν αποκαλύπτουμε ότι το email δεν υπάρχει (security best practice)
            return;
        }

        User user = userOpt.get();

        // Διαγράφουμε τυχόν προηγούμενα tokens του χρήστη (μόνο ένα ενεργό token κάθε φορά)
        tokenRepository.deleteByUser(user);

        // Δημιουργούμε νέο ασφαλές token
        String token = generateSecureToken();
        PasswordResetToken resetToken = new PasswordResetToken(token, user);
        tokenRepository.save(resetToken);

        // Στέλνουμε το email
        emailService.sendPasswordResetEmail(user.getEmail(), user.getFullName(), token);

        log.info("Password reset token created for user: {}", user.getUsername());
    }

    /**
     * Επικυρώνει ένα token και επιστρέφει true αν είναι έγκυρο (δεν έχει λήξει, δεν έχει χρησιμοποιηθεί).
     */
    public boolean validateToken(String token) {
        Optional<PasswordResetToken> tokenOpt = tokenRepository.findByToken(token);
        return tokenOpt.isPresent() && tokenOpt.get().isValid();
    }

    /**
     * Αλλάζει τον κωδικό πρόσβασης χρησιμοποιώντας ένα έγκυρο token.
     * Σηματοδοτεί το token ως χρησιμοποιημένο μετά την επιτυχή αλλαγή.
     */
    @Transactional
    public boolean resetPassword(String token, String newPassword) {
        Optional<PasswordResetToken> tokenOpt = tokenRepository.findByToken(token);

        if (tokenOpt.isEmpty() || !tokenOpt.get().isValid()) {
            log.warn("Invalid or expired password reset token used: {}", token);
            return false;
        }

        PasswordResetToken resetToken = tokenOpt.get();
        User user = resetToken.getUser();

        // Ενημερώνουμε τον κωδικό πρόσβασης
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        // Σηματοδοτούμε το token ως χρησιμοποιημένο (single-use)
        resetToken.setUsed(true);
        tokenRepository.save(resetToken);

        log.info("Password successfully reset for user: {}", user.getUsername());
        return true;
    }

    /**
     * Καθαρίζει τα ληγμένα tokens από τη βάση δεδομένων (μπορεί να κληθεί περιοδικά).
     */
    @Transactional
    public void cleanupExpiredTokens() {
        tokenRepository.deleteExpiredTokens(LocalDateTime.now());
    }

    /**
     * Δημιουργεί ένα κρυπτογραφικά ασφαλές, τυχαίο token.
     */
    private String generateSecureToken() {
        byte[] randomBytes = new byte[32];
        SECURE_RANDOM.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }
}
