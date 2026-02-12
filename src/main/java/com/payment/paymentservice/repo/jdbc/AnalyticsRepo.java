package com.payment.paymentservice.repo.jdbc;

import com.payment.paymentservice.dto.AnalyticsDto;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class AnalyticsRepo {

    private final JdbcTemplate jdbcTemplate;

    // 1. Дневная статистика платежей
    public List<AnalyticsDto> getDailyPaymentStats(LocalDate startDate, LocalDate endDate) {
        String sql = """
            SELECT 
                DATE(p.created_at) as date,
                COUNT(p.id) as payment_count,
                COALESCE(SUM(p.amount), 0) as total_amount,
                COALESCE(AVG(p.amount), 0) as avg_amount,
                COUNT(DISTINCT p.user_id) as unique_payers,
                COUNT(CASE WHEN p.status = 'COMPLETED' THEN 1 END) as successful_payments,
                COUNT(CASE WHEN p.status = 'FAILED' THEN 1 END) as failed_payments
            FROM payments p
            WHERE DATE(p.created_at) BETWEEN ? AND ?
            GROUP BY DATE(p.created_at)
            ORDER BY date DESC
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                        AnalyticsDto.builder()
                                .date(rs.getDate("date").toLocalDate())
                                .paymentCount(rs.getInt("payment_count"))
                                .totalAmount(rs.getBigDecimal("total_amount"))
                                .avgAmount(rs.getBigDecimal("avg_amount"))
                                .uniquePayers(rs.getInt("unique_payers"))
                                .successfulPayments(rs.getInt("successful_payments"))
                                .failedPayments(rs.getInt("failed_payments"))
                                .generatedAt(LocalDateTime.now())
                                .build(),
                startDate, endDate
        );
    }

    // 2. Сводная статистика
    public PaymentSummary getPaymentSummary() {
        String sql = """
            SELECT 
                COUNT(*) as total_payments,
                COALESCE(SUM(CASE WHEN status = 'COMPLETED' THEN amount ELSE 0 END), 0) as total_revenue,
                COALESCE(AVG(CASE WHEN status = 'COMPLETED' THEN amount END), 0) as avg_payment,
                COUNT(DISTINCT user_id) as total_customers
            FROM payments
            """;

        try {
            return jdbcTemplate.queryForObject(sql, (rs, rowNum) ->
                    new PaymentSummary(
                            rs.getLong("total_payments"),
                            rs.getBigDecimal("total_revenue"),
                            rs.getBigDecimal("avg_payment"),
                            rs.getLong("total_customers")
                    )
            );
        } catch (Exception e) {
            // Если таблица пуста или не существует
            return new PaymentSummary(0L, BigDecimal.ZERO, BigDecimal.ZERO, 0L);
        }
    }

    // 3. Комплексная дневная статистика (платежи + пользователи)
    public List<AnalyticsDto> getComprehensiveDailyStats(LocalDate startDate, LocalDate endDate) {
        String sql = """
            WITH daily_payments AS (
                SELECT 
                    DATE(created_at) as date,
                    COUNT(*) as payment_count,
                    COALESCE(SUM(amount), 0) as total_amount,
                    COUNT(DISTINCT user_id) as payment_users
                FROM payments
                WHERE DATE(created_at) BETWEEN ? AND ?
                GROUP BY DATE(created_at)
            ),
            daily_users AS (
                SELECT 
                    DATE(created_at) as date,
                    COUNT(*) as new_users
                FROM users
                WHERE DATE(created_at) BETWEEN ? AND ?
                GROUP BY DATE(created_at)
            )
            SELECT 
                COALESCE(dp.date, du.date) as date,
                COALESCE(dp.payment_count, 0) as payment_count,
                COALESCE(dp.total_amount, 0) as total_amount,
                COALESCE(dp.payment_users, 0) as active_users,
                COALESCE(du.new_users, 0) as new_users
            FROM daily_payments dp
            FULL OUTER JOIN daily_users du ON dp.date = du.date
            ORDER BY date DESC
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                        AnalyticsDto.builder()
                                .date(rs.getDate("date").toLocalDate())
                                .paymentCount(rs.getInt("payment_count"))
                                .totalAmount(rs.getBigDecimal("total_amount"))
                                .activeUsers(rs.getInt("active_users"))
                                .newUsers(rs.getInt("new_users"))
                                .generatedAt(LocalDateTime.now())
                                .build(),
                startDate, endDate, startDate, endDate
        );
    }

    // 4. Метрики за последние 7 дней
    public Map<String, Object> getLast7DaysMetrics() {
        String sql = """
            SELECT 
                COUNT(DISTINCT user_id) as active_users_last_7_days,
                COALESCE(AVG(amount), 0) as avg_payment,
                COUNT(CASE WHEN status = 'COMPLETED' THEN 1 END) as completed_payments,
                COUNT(CASE WHEN status = 'FAILED' THEN 1 END) as failed_payments,
                COALESCE(SUM(CASE WHEN status = 'COMPLETED' THEN amount ELSE 0 END), 0) as revenue_last_7_days
            FROM payments 
            WHERE created_at >= CURRENT_DATE - INTERVAL '7 days'
            """;

        return jdbcTemplate.queryForMap(sql);
    }

    public record PaymentSummary(
            long totalPayments,
            BigDecimal totalRevenue,
            BigDecimal avgPayment,
            long totalCustomers
    ) {}
}