package com.payment.paymentservice.controller;

import com.payment.paymentservice.dto.AnalyticsDto;
import com.payment.paymentservice.sevice.AnalyticsService;
import com.payment.paymentservice.sevice.impl.AnalyticsServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/payments/daily")
    public ResponseEntity<List<AnalyticsDto>> getDailyPayments(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(analyticsService.getDailyPaymentStats(startDate, endDate));
    }

    @GetMapping("/comprehensive/daily")
    public ResponseEntity<List<AnalyticsDto>> getComprehensiveDaily(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(analyticsService.getComprehensiveDailyStats(startDate, endDate));
    }

    @GetMapping("/system-metrics")
    public ResponseEntity<AnalyticsServiceImpl.SystemMetrics> getSystemMetrics() {
        return ResponseEntity.ok(analyticsService.getSystemMetrics());
    }
}
