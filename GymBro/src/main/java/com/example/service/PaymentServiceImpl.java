package com.example.service;

import com.example.model.Payment;
import com.example.model.User;
import com.example.model.Membership;
import com.example.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;

@Service
public class PaymentServiceImpl implements PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentServiceImpl.class);
    private final PaymentRepository paymentRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Override
    @Transactional
    public Payment recordPayment(User user, Membership membership, BigDecimal amount, LocalDate paymentDate, String description) {
        log.info("Recording payment: user={}, amount={}, date={}, description={}", 
                 user.getUsername(), amount, paymentDate, description);
        
        Payment payment = new Payment(user, membership, amount, paymentDate, description);
        Payment saved = paymentRepository.save(payment);
        
        log.info("Payment recorded with ID: {}", saved.getId());
        return saved;
    }

    @Override
    public List<Payment> getPaymentsByUser(User user) {
        return paymentRepository.findByUserOrderByPaymentDateDesc(user);
    }

    @Override
    public List<Payment> getPaymentsByDateRange(LocalDate startDate, LocalDate endDate) {
        return paymentRepository.findByDateRange(startDate, endDate);
    }

    @Override
    public List<Payment> getPaymentsByUserAndDateRange(User user, LocalDate startDate, LocalDate endDate) {
        return paymentRepository.findByUserAndDateRange(user, startDate, endDate);
    }

    @Override
    public BigDecimal getTotalByDateRange(LocalDate startDate, LocalDate endDate) {
        List<Payment> payments = getPaymentsByDateRange(startDate, endDate);
        return payments.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
