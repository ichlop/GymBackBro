package com.example.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Service υπεύθυνο για την αποστολή emails (π.χ. password reset).
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${app.base-url}")
    private String baseUrl;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Στέλνει email επαναφοράς κωδικού πρόσβασης με link που περιέχει το token.
     */
    public void sendPasswordResetEmail(String toEmail, String fullName, String token) {
        String resetLink = baseUrl + "/reset-password?token=" + token;

        String subject = "BFit - Επαναφορά Κωδικού Πρόσβασης";
        String body = String.format(
                "Γεια σου %s,\n\n" +
                "Λάβαμε αίτημα για επαναφορά του κωδικού πρόσβασής σου στο BFit Gym.\n\n" +
                "Πάτησε τον παρακάτω σύνδεσμο για να ορίσεις νέο κωδικό:\n%s\n\n" +
                "Ο σύνδεσμος αυτός είναι έγκυρος για 30 λεπτά.\n\n" +
                "Αν δεν έκανες εσύ αυτό το αίτημα, μπορείς να αγνοήσεις αυτό το email.\n\n" +
                "Με εκτίμηση,\nΗ ομάδα του BFit Gym",
                fullName, resetLink
        );

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Password reset email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send password reset email to: {}", toEmail, e);
            throw new RuntimeException("Failed to send password reset email", e);
        }
    }
}
