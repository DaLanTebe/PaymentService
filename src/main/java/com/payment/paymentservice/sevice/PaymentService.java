package com.payment.paymentservice.sevice;

import com.payment.paymentservice.dto.PaymentDto;
import com.payment.paymentservice.model.postgres.Payment;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface PaymentService {

    PaymentDto createPayment(PaymentDto paymentDto);

    PaymentDto getPaymentById(Long id);

    PaymentDto updatePaymentStatus(Long id, Payment.PaymentStatus status);

    void cancelPayment(Long id);

    PaymentDto refundPayment(Long id);

    List<PaymentDto> getUserPayments(Long userId);

    Map<String, Object> getPaymentStatistics(LocalDateTime startDate, LocalDateTime endDate);

    BigDecimal getTotalRevenue();

    long getSuccessfulPaymentsCount();
}
