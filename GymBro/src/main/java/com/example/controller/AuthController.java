package com.example.controller;

import com.example.model.User;
import com.example.service.PasswordResetService;
import com.example.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Renders the login/signup pages and handles the signup form submission.
 * Delegates all persistence/validation/password-hashing to {@link UserService}
 * so there is a single, canonical registration code path shared with the
 * REST signup endpoint ({@code POST /users/signup}).
 *
 * Also handles the forgot-password / reset-password flow via
 * {@link PasswordResetService}.
 */
@Controller
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final UserService userService;
    private final PasswordResetService passwordResetService;

    public AuthController(UserService userService, PasswordResetService passwordResetService) {
        this.userService = userService;
        this.passwordResetService = passwordResetService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/signup")
    public String signupForm(Model model) {
        model.addAttribute("user", new User());
        return "signup";
    }

    @PostMapping("/signup")
    public String signupSubmit(@ModelAttribute("user") User user, RedirectAttributes redirectAttributes) {
        if (isBlank(user.getUsername()) || isBlank(user.getEmail())
                || isBlank(user.getFullName()) || isBlank(user.getPassword())) {
            redirectAttributes.addFlashAttribute("error", "Παρακαλώ συμπληρώστε όλα τα πεδία.");
            return "redirect:/signup";
        }
        if (userService.existsByUsername(user.getUsername()) || userService.existsByEmail(user.getEmail())) {
            redirectAttributes.addFlashAttribute("error", "Το username ή το email χρησιμοποιείται ήδη.");
            return "redirect:/signup";
        }
        userService.registerNewUser(user);
        return "redirect:/login";
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    // ----- Forgot / Reset Password -----

    @GetMapping("/forgot-password")
    public String forgotPasswordForm() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgotPasswordSubmit(@RequestParam String email, RedirectAttributes redirectAttributes) {
        if (isBlank(email)) {
            redirectAttributes.addFlashAttribute("error", "Παρακαλώ εισάγετε το email σας.");
            return "redirect:/forgot-password";
        }

        try {
            passwordResetService.initiatePasswordReset(email);
        } catch (Exception e) {
            log.error("Error initiating password reset for email: {}", email, e);
            // Δεν αποκαλύπτουμε λεπτομέρειες σφάλματος στον χρήστη
        }

        // Πάντα εμφανίζουμε το ίδιο μήνυμα επιτυχίας, ανεξάρτητα αν το email υπάρχει,
        // για να αποφύγουμε user enumeration attacks.
        redirectAttributes.addFlashAttribute("success",
                "Αν το email αυτό υπάρχει στο σύστημά μας, θα λάβετε σύνδεσμο επαναφοράς κωδικού.");
        return "redirect:/forgot-password";
    }

    @GetMapping("/reset-password")
    public String resetPasswordForm(@RequestParam String token, Model model) {
        boolean valid = passwordResetService.validateToken(token);
        model.addAttribute("token", token);
        model.addAttribute("tokenValid", valid);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String resetPasswordSubmit(@RequestParam String token,
                                       @RequestParam String password,
                                       @RequestParam String confirmPassword,
                                       RedirectAttributes redirectAttributes) {
        if (isBlank(password) || isBlank(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Παρακαλώ συμπληρώστε όλα τα πεδία.");
            return "redirect:/reset-password?token=" + token;
        }

        if (!password.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Οι κωδικοί δεν ταιριάζουν.");
            return "redirect:/reset-password?token=" + token;
        }

        if (password.length() < 6) {
            redirectAttributes.addFlashAttribute("error", "Ο κωδικός πρέπει να έχει τουλάχιστον 6 χαρακτήρες.");
            return "redirect:/reset-password?token=" + token;
        }

        boolean success = passwordResetService.resetPassword(token, password);

        if (!success) {
            redirectAttributes.addFlashAttribute("error",
                    "Ο σύνδεσμος επαναφοράς έχει λήξει ή είναι μη έγκυρος. Παρακαλώ ζητήστε νέο σύνδεσμο.");
            return "redirect:/forgot-password";
        }

        redirectAttributes.addFlashAttribute("success",
                "Ο κωδικός σας άλλαξε επιτυχώς! Μπορείτε τώρα να συνδεθείτε.");
        return "redirect:/login";
    }
}
