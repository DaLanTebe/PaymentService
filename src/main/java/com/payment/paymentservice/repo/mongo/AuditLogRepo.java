package com.payment.paymentservice.repo.mongo;

import com.payment.paymentservice.model.mongo.AuditLog;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface AuditLogRepo extends MongoRepository<AuditLog, String> {
    long countByAction(String action);
    long countByUserIdAndAction(Long userId, String action);
    long countByTimestampBetween(LocalDateTime start, LocalDateTime end);
}
