package com.example.controller;

import com.example.model.Payment;
import com.example.model.User;
import com.example.model.Membership;
import com.example.service.PaymentService;
import com.example.service.UserService;
import com.example.service.MembershipService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);
    private final PaymentService paymentService;
    private final UserService userService;
    private final MembershipService membershipService;

    public PaymentController(PaymentService paymentService, UserService userService, MembershipService membershipService) {
        this.paymentService = paymentService;
        this.userService = userService;
        this.membershipService = membershipService;
    }

    /**
     * Get all payments for a user
     */
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ATHLETE')")
    public ResponseEntity<List<Map<String, Object>>> getPaymentsByUser(@PathVariable Long userId) {
        User user = userService.findUserById(userId);
        if (user == null) {
            return ResponseEntity.badRequest().build();
        }
        List<Payment> payments = paymentService.getPaymentsByUser(user);
        return ResponseEntity.ok(convertPaymentsToMap(payments));
    }

    /**
     * Get payments by date range
     */
    @GetMapping("/date-range")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getPaymentsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        List<Payment> payments = paymentService.getPaymentsByDateRange(startDate, endDate);
        BigDecimal total = paymentService.getTotalByDateRange(startDate, endDate);
        
        Map<String, Object> response = new HashMap<>();
        response.put("payments", convertPaymentsToMap(payments));
        response.put("total", total);
        response.put("count", payments.size());
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get payments for a user in a date range
     */
    @GetMapping("/user/{userId}/date-range")
    @PreAuthorize("hasAnyRole('ADMIN', 'ATHLETE')")
    public ResponseEntity<Map<String, Object>> getPaymentsByUserAndDateRange(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        User user = userService.findUserById(userId);
        if (user == null) {
            return ResponseEntity.badRequest().build();
        }
        
        List<Payment> payments = paymentService.getPaymentsByUserAndDateRange(user, startDate, endDate);
        BigDecimal total = payments.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Map<String, Object> response = new HashMap<>();
        response.put("payments", convertPaymentsToMap(payments));
        response.put("total", total);
        response.put("count", payments.size());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Convert Payment objects to Map to avoid Hibernate lazy loading issues
     */
    private List<Map<String, Object>> convertPaymentsToMap(List<Payment> payments) {
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        for (Payment p : payments) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", p.getId());
            map.put("amount", p.getAmount());
            map.put("paymentDate", p.getPaymentDate());
            map.put("description", p.getDescription());
            map.put("createdAt", p.getCreatedAt());
            
            // User info
            if (p.getUser() != null) {
                Map<String, Object> userMap = new HashMap<>();
                userMap.put("id", p.getUser().getId());
                userMap.put("username", p.getUser().getUsername());
                userMap.put("email", p.getUser().getEmail());
                map.put("user", userMap);
            }
            
            // Membership info
            if (p.getMembership() != null) {
                Map<String, Object> membershipMap = new HashMap<>();
                membershipMap.put("id", p.getMembership().getId());
                map.put("membership", membershipMap);
            }
            
            result.add(map);
        }
        return result;
    }

    /**
     * Record a payment
     */
    @PostMapping("/record")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> recordPayment(@RequestBody PaymentRecordRequest request) {
        log.info("Recording payment: userId={}, amount={}, date={}", 
                 request.getUserId(), request.getAmount(), request.getPaymentDate());
        
        User user = userService.findUserById(request.getUserId());
        if (user == null) {
            return ResponseEntity.badRequest().body("User not found");
        }
        
        Membership membership = null;
        if (request.getMembershipId() != null) {
            Optional<Membership> opt = membershipService.getMembershipById(request.getMembershipId());
            if (opt.isPresent()) {
                membership = opt.get();
            }
        }
        
        Payment payment = paymentService.recordPayment(
                user,
                membership,
                new BigDecimal(request.getAmount()),
                LocalDate.parse(request.getPaymentDate()),
                request.getDescription()
        );
        
        log.info("Payment recorded with ID: {}", payment.getId());
        
        Map<String, Object> response = new HashMap<>();
        response.put("payment", payment);
        response.put("message", "Payment recorded successfully");
        
        return ResponseEntity.ok(response);
    }
    
    // Inner class for payment recording request
    public static class PaymentRecordRequest {
        private Long userId;
        private Long membershipId;
        private Double amount;
        private String paymentDate;
        private String description;
        
        // Getters & Setters
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        
        public Long getMembershipId() { return membershipId; }
        public void setMembershipId(Long membershipId) { this.membershipId = membershipId; }
        
        public Double getAmount() { return amount; }
        public void setAmount(Double amount) { this.amount = amount; }
        
        public String getPaymentDate() { return paymentDate; }
        public void setPaymentDate(String paymentDate) { this.paymentDate = paymentDate; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }
}
