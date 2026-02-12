package com.payment.paymentservice.sevice;

import com.payment.paymentservice.dto.AnalyticsDto;
import com.payment.paymentservice.sevice.impl.AnalyticsServiceImpl;

import java.time.LocalDate;
import java.util.List;

public interface AnalyticsService {
    AnalyticsServiceImpl.SystemMetrics getSystemMetrics();
    List<AnalyticsDto> getDailyPaymentStats(LocalDate startDate, LocalDate endDate);
    List<AnalyticsDto> getComprehensiveDailyStats(LocalDate startDate, LocalDate endDate);
}
