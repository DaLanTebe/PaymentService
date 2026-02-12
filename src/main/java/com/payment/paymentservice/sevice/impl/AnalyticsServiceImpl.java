package com.payment.paymentservice.sevice.impl;

import com.payment.paymentservice.dto.AnalyticsDto;
import com.payment.paymentservice.repo.jdbc.AnalyticsRepo;
import com.payment.paymentservice.repo.mongo.AuditLogRepo;
import com.payment.paymentservice.repo.mongo.UserEventRepo;
import com.payment.paymentservice.repo.postgres.PaymentRepo;
import com.payment.paymentservice.repo.postgres.UserProfileRepo;
import com.payment.paymentservice.sevice.AnalyticsService;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsServiceImpl implements AnalyticsService {

    private final UserProfileRepo userProfileRepository;
    private final PaymentRepo paymentRepository;
    private final UserEventRepo userEventRepository;
    private final AuditLogRepo auditLogRepository;
    private final MongoTemplate mongoTemplate;
    private final AnalyticsRepo analyticsRepo;

    // 1. Простой метод - только JDBC
    @Override
    @Transactional(readOnly = true)
    public List<AnalyticsDto> getDailyPaymentStats(LocalDate startDate, LocalDate endDate) {
        return analyticsRepo.getDailyPaymentStats(startDate, endDate);
    }

    // 2. Комплексный метод - все источники данных
    @Override
    @Transactional(readOnly = true)
    public SystemMetrics getSystemMetrics() {
        log.info("Collecting system metrics from all data sources");

        // 1. PostgreSQL через JPA
        long totalUsers = userProfileRepository.count();
        long totalPayments = paymentRepository.count();

        // 2. PostgreSQL через JDBC
        AnalyticsRepo.PaymentSummary paymentSummary = analyticsRepo.getPaymentSummary();
        Map<String, Object> last7DaysMetrics = analyticsRepo.getLast7DaysMetrics();

        // 3. MongoDB
        long totalEvents = userEventRepository.count();
        long totalAuditLogs = auditLogRepository.count();
        Map<String, Long> eventsByType = getMongoEventsByType();

        // 4. Собираем результат
        return SystemMetrics.builder()
                .timestamp(Instant.now())
                .users(totalUsers)
                .payments(totalPayments)
                .totalRevenue(paymentSummary.totalRevenue())
                .avgPayment(paymentSummary.avgPayment())
                .customers(paymentSummary.totalCustomers())
                .events(totalEvents)
                .auditLogs(totalAuditLogs)
                .eventsByType(eventsByType)
                .last7DaysMetrics(last7DaysMetrics)
                .build();
    }

    // 3. Комплексная дневная статистика
    @Override
    @Transactional(readOnly = true)
    public List<AnalyticsDto> getComprehensiveDailyStats(LocalDate startDate, LocalDate endDate) {
        return analyticsRepo.getComprehensiveDailyStats(startDate, endDate);
    }

    private Map<String, Long> getMongoEventsByType() {
        try {
            GroupOperation groupByEventType = Aggregation.group("eventType").count().as("count");

            Aggregation aggregation = Aggregation.newAggregation(
                    groupByEventType,
                    Aggregation.sort(Sort.Direction.DESC, "count")
            );

            AggregationResults<EventCount> results = mongoTemplate.aggregate(
                    aggregation, "user_events", EventCount.class
            );

            return results.getMappedResults().stream()
                    .collect(java.util.stream.Collectors.toMap(
                            EventCount::getEventType,
                            EventCount::getCount
                    ));
        } catch (Exception e) {
            log.warn("Could not aggregate MongoDB events: {}", e.getMessage());
            return Map.of();
        }
    }

    @Data
    public static class EventCount {
        private String eventType;
        private Long count;

        public String getEventType() {
            return eventType;
        }

        public void setEventType(String eventType) {
            this.eventType = eventType;
        }

        public Long getCount() {
            return count;
        }

        public void setCount(Long count) {
            this.count = count;
        }
    }

    @Data
    @Builder
    public static class SystemMetrics {
        private Instant timestamp;
        private long users;
        private long payments;
        private BigDecimal totalRevenue;
        private BigDecimal avgPayment;
        private long customers;
        private long events;
        private long auditLogs;
        private Map<String, Long> eventsByType;
        private Map<String, Object> last7DaysMetrics;
    }
}
