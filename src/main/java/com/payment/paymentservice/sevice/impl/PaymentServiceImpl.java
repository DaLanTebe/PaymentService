package com.payment.paymentservice.sevice.impl;

import com.payment.paymentservice.dto.PaymentDto;

import com.payment.paymentservice.model.postgres.Payment;
import com.payment.paymentservice.model.postgres.UserProfile;
import com.payment.paymentservice.repo.postgres.PaymentRepo;

import com.payment.paymentservice.repo.postgres.UserProfileRepo;
import com.payment.paymentservice.sevice.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepo paymentRepository;
    private final UserProfileRepo userProfileRepository;

    @Override
    @Transactional
    public PaymentDto createPayment(PaymentDto paymentDto) {
        log.info("Creating payment for user: {}", paymentDto.getUserId());

        UserProfile userProfile = userProfileRepository.findById(paymentDto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Payment payment = Payment.builder()
                .amount(paymentDto.getAmount())
                .currency(paymentDto.getCurrency())
                .description(paymentDto.getDescription())
                .status(Payment.PaymentStatus.PENDING)
                .transactionId(generateTransactionId())
                .externalReference(paymentDto.getExternalReference())
                .userProfile(userProfile)
                .build();

        Payment saved = paymentRepository.save(payment);
        log.info("Payment created with ID: {}", saved.getId());

        return mapToDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentDto getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        return mapToDto(payment);
    }

    @Override
    @Transactional
    public PaymentDto updatePaymentStatus(Long id, Payment.PaymentStatus status) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        payment.setStatus(status);
        Payment updated = paymentRepository.save(payment);

        log.info("Payment {} status updated to {}", id, status);
        return mapToDto(updated);
    }

    @Override
    @Transactional
    public void cancelPayment(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if (payment.getStatus() == Payment.PaymentStatus.COMPLETED) {
            throw new IllegalStateException("Cannot cancel completed payment");
        }

        payment.setStatus(Payment.PaymentStatus.CANCELLED);
        paymentRepository.save(payment);

        log.info("Payment {} cancelled", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentDto> getUserPayments(Long userId) {
        return paymentRepository.findByUserId(userId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getPaymentStatistics(LocalDateTime startDate, LocalDateTime endDate) {
        Object[] stats = paymentRepository.getPaymentStatsForPeriod(startDate, endDate);

        return Map.of(
                "totalCount", stats[0],
                "totalAmount", stats[1],
                "averageAmount", stats[2],
                "completedCount", stats[3],
                "failedCount", stats[4],
                "period", Map.of("start", startDate, "end", endDate)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalRevenue() {
        return paymentRepository.getTotalRevenue().orElse(BigDecimal.ZERO);
    }

    @Override
    @Transactional(readOnly = true)
    public long getSuccessfulPaymentsCount() {
        return paymentRepository.countByStatus(Payment.PaymentStatus.COMPLETED);
    }

    private String generateTransactionId() {
        return "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private PaymentDto mapToDto(Payment payment) {
        return PaymentDto.builder()
                .id(payment.getId())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .status(payment.getStatus().name())
                .description(payment.getDescription())
                .transactionId(payment.getTransactionId())
                .externalReference(payment.getExternalReference())
                .userId(payment.getUserProfile().getId())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }

    // Для refund - если нужно
    @Override
    @Transactional
    public PaymentDto refundPayment(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if (!payment.canBeRefunded()) {
            throw new IllegalStateException("Payment cannot be refunded");
        }

        // Создаем возвратный платеж
        Payment refund = Payment.builder()
                .amount(payment.getAmount().negate()) // Отрицательная сумма
                .currency(payment.getCurrency())
                .description("Refund for payment: " + payment.getTransactionId())
                .status(Payment.PaymentStatus.REFUNDED)
                .transactionId("REF-" + payment.getTransactionId())
                .externalReference(payment.getExternalReference() + "-REFUND")
                .userProfile(payment.getUserProfile())
                .build();

        Payment savedRefund = paymentRepository.save(refund);

        // Обновляем оригинальный платеж
        payment.setStatus(Payment.PaymentStatus.REFUNDED);
        paymentRepository.save(payment);

        log.info("Payment {} refunded, refund ID: {}", id, savedRefund.getId());
        return mapToDto(savedRefund);
    }
}
