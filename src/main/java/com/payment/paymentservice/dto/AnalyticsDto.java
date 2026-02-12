package com.payment.paymentservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsDto {

    // Основные поля для JDBC запросов
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate date;

    // Платежная статистика (из payments таблицы)
    private Integer paymentCount;
    private BigDecimal totalAmount;
    private BigDecimal avgAmount;
    private Integer uniquePayers;
    private Integer successfulPayments;
    private Integer failedPayments;

    // Пользовательская статистика (опционально)
    private Integer newUsers;
    private Integer activeUsers;

    // События (из MongoDB, но можно агрегировать)
    private Integer totalEvents;

    // Дополнительные поля
    private Map<String, Object> additionalMetrics;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime generatedAt;

    @Builder.Default
    private String period = "DAILY";

    // Геттер для обратной совместимости с фронтом
    public BigDecimal getTotalRevenue() {
        return totalAmount;
    }

    public BigDecimal getAvgTransaction() {
        return avgAmount;
    }

    public Integer getCompletedPayments() {
        return successfulPayments;
    }
}