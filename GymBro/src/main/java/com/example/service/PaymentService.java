package com.example.service;

import com.example.model.Payment;
import com.example.model.User;
import com.example.model.Membership;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;

public interface PaymentService {
    Payment recordPayment(User user, Membership membership, BigDecimal amount, LocalDate paymentDate, String description);
    List<Payment> getPaymentsByUser(User user);
    List<Payment> getPaymentsByDateRange(LocalDate startDate, LocalDate endDate);
    List<Payment> getPaymentsByUserAndDateRange(User user, LocalDate startDate, LocalDate endDate);
    BigDecimal getTotalByDateRange(LocalDate startDate, LocalDate endDate);
}
