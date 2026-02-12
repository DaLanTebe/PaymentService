package com.payment.paymentservice.repo.postgres;


import com.payment.paymentservice.model.postgres.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepo extends JpaRepository<Payment, Long> {

    // 1. Основные методы уже есть от JpaRepository:
    // - count()
    // - findAll()
    // - findById()
    // - save()
    // - deleteById()
    // и т.д.

    // 2. Сумма всех успешных платежей
    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.status = 'COMPLETED'")
    Optional<BigDecimal> getTotalRevenue();

    // 3. Количество платежей по статусу
    long countByStatus(Payment.PaymentStatus status);

    // 4. Поиск платежей по пользователю
    List<Payment> findByUserId(Long userId);
    Page<Payment> findByUserId(Long userId, Pageable pageable);

    // 5. Поиск платежей по статусу
    List<Payment> findByStatus(Payment.PaymentStatus status);
    Page<Payment> findByStatus(Payment.PaymentStatus status, Pageable pageable);

    // 6. Поиск платежей по пользователю и статусу
    List<Payment> findByUserIdAndStatus(Long userId, Payment.PaymentStatus status);

    // 7. Поиск по transactionId (уникальный)
    Optional<Payment> findByTransactionId(String transactionId);

    // 8. Поиск платежей за период
    List<Payment> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    // 9. Поиск платежей пользователя за период
    @Query("SELECT p FROM Payment p WHERE p.user.id = :userId " +
            "AND p.createdAt BETWEEN :startDate AND :endDate " +
            "ORDER BY p.createdAt DESC")
    List<Payment> findUserPaymentsByPeriod(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    // 10. Сумма платежей пользователя
    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.user.id = :userId AND p.status = 'COMPLETED'")
    Optional<BigDecimal> getTotalAmountByUserId(@Param("userId") Long userId);

    // 11. Средний платеж пользователя
    @Query("SELECT AVG(p.amount) FROM Payment p WHERE p.user.id = :userId AND p.status = 'COMPLETED'")
    Optional<BigDecimal> getAverageAmountByUserId(@Param("userId") Long userId);

    // 12. Статистика платежей за период
    @Query(value = """
        SELECT 
            COUNT(*) as total_count,
            SUM(CASE WHEN status = 'COMPLETED' THEN amount ELSE 0 END) as total_amount,
            AVG(CASE WHEN status = 'COMPLETED' THEN amount END) as avg_amount,
            COUNT(CASE WHEN status = 'COMPLETED' THEN 1 END) as completed_count,
            COUNT(CASE WHEN status = 'FAILED' THEN 1 END) as failed_count
        FROM payments
        WHERE created_at BETWEEN :startDate AND :endDate
        """, nativeQuery = true)
    Object[] getPaymentStatsForPeriod(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    // 13. Последние N платежей
    List<Payment> findTop10ByOrderByCreatedAtDesc();

    // 14. Проверка существования платежа по external_reference
    boolean existsByExternalReference(String externalReference);

    // 15. Поиск неудачных платежей за период
    @Query("SELECT p FROM Payment p WHERE p.status = 'FAILED' " +
            "AND p.createdAt >= :since " +
            "ORDER BY p.createdAt DESC")
    List<Payment> findFailedPaymentsSince(@Param("since") LocalDateTime since);
}