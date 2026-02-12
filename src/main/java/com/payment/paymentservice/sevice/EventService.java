package com.payment.paymentservice.sevice;

import com.payment.paymentservice.dto.EventDto;
import com.payment.paymentservice.model.mongo.UserEvent;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface EventService {

    UserEvent createEvent(EventDto eventDto);
    UserEvent createEvent(Long userId, String eventType, Map<String, Object> eventData);
    UserEvent createErrorEvent(Long userId, String eventType, String errorCode, String errorMessage);
    List<UserEvent> getUserEvents(Long userId);
    List<UserEvent> getUserEvents(Long userId, int page, int size);
    List<UserEvent> getEventsByType(String eventType, LocalDateTime start, LocalDateTime end);
    Map<String, Long> getEventStatistics(LocalDateTime start, LocalDateTime end);
    List<UserEvent> getRecentEvents(int limit);
    void cleanupOldEvents(LocalDateTime cutoffDate);
    String exportEvents(LocalDateTime start, LocalDateTime end, String format);
}