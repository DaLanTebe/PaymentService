package com.payment.paymentservice.repo.mongo;

import com.payment.paymentservice.model.mongo.UserEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface UserEventRepo extends MongoRepository<UserEvent, String> {

    // Основные методы
    List<UserEvent> findByUserId(Long userId);
    Page<UserEvent> findByUserId(Long userId, Pageable pageable);
    List<UserEvent> findByEventType(String eventType);

    // Методы с Instant (правильный тип для MongoDB)
    List<UserEvent> findByTimestampBetween(Instant start, Instant end);
    List<UserEvent> findByEventTypeAndTimestampBetween(String eventType, Instant start, Instant end);
    List<UserEvent> findByUserIdAndTimestampBetween(Long userId, Instant start, Instant end);

    // Подсчеты с Instant
    long countByTimestampBetween(Instant start, Instant end);
    long countByEventTypeAndTimestampBetween(String eventType, Instant start, Instant end);
    long countByUserIdAndTimestampBetween(Long userId, Instant start, Instant end);

    // Другие методы
    long countByUserId(Long userId);
    long countByEventType(String eventType);
    List<UserEvent> findTop10ByOrderByTimestampDesc();
    List<UserEvent> findByTimestampBefore(Instant timestamp);
    void deleteByTimestampBefore(Instant timestamp);
}
