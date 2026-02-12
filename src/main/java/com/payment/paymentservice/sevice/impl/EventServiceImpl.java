package com.payment.paymentservice.sevice.impl;

import com.payment.paymentservice.dto.EventDto;
import com.payment.paymentservice.model.mongo.UserEvent;
import com.payment.paymentservice.repo.mongo.UserEventRepo;
import com.payment.paymentservice.sevice.EventService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventServiceImpl implements EventService {

    private final UserEventRepo userEventRepository;
    private final HttpServletRequest request;

    @Override
    public UserEvent createEvent(EventDto eventDto) {
        UserEvent event = UserEvent.builder()
                .userId(eventDto.getUserId())
                .keycloakId(eventDto.getKeycloakId())
                .eventType(eventDto.getEventType())
                .eventSubtype(eventDto.getEventSubtype())
                .eventData(eventDto.getEventData())
                .metadata(eventDto.getMetadata())
                .sessionId(eventDto.getSessionId())
                .ipAddress(getClientIp())
                .userAgent(request.getHeader("User-Agent"))
                .deviceInfo(extractDeviceInfo(request))
                .timestamp(Instant.now())
                .durationMs(eventDto.getDurationMs())
                .success(eventDto.isSuccess())
                .errorCode(eventDto.getErrorCode())
                .errorMessage(eventDto.getErrorMessage())
                .correlationId(eventDto.getCorrelationId())
                .expireAt(Instant.now().plusSeconds(7776000))
                .build();

        UserEvent saved = userEventRepository.save(event);
        log.debug("Event created: {} for user {}", eventDto.getEventType(), eventDto.getUserId());
        return saved;
    }

    @Override
    public UserEvent createEvent(Long userId, String eventType, Map<String, Object> eventData) {
        // Используем EventDto для создания
        EventDto eventDto = EventDto.builder()
                .userId(userId)
                .eventType(eventType)
                .eventData(eventData)
                .ipAddress(getClientIp())
                .userAgent(request.getHeader("User-Agent"))
                .success(true)
                .build();

        return createEvent(eventDto);
    }

    @Override
    public UserEvent createErrorEvent(Long userId, String eventType, String errorCode, String errorMessage) {
        EventDto eventDto = EventDto.builder()
                .userId(userId)
                .eventType(eventType)
                .errorCode(errorCode)
                .errorMessage(errorMessage)
                .ipAddress(getClientIp())
                .userAgent(request.getHeader("User-Agent"))
                .success(false)
                .build();

        return createEvent(eventDto);
    }

    @Override
    public List<UserEvent> getUserEvents(Long userId) {
        return userEventRepository.findByUserId(userId);
    }

    @Override
    public List<UserEvent> getUserEvents(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        return userEventRepository.findByUserId(userId, pageable).getContent();
    }

    @Override
    public List<UserEvent> getEventsByType(String eventType, LocalDateTime start, LocalDateTime end) {
        Instant startInstant = start.atZone(ZoneId.systemDefault()).toInstant();
        Instant endInstant = end.atZone(ZoneId.systemDefault()).toInstant();

        return userEventRepository.findByEventTypeAndTimestampBetween(eventType, startInstant, endInstant);
    }

    @Override
    public Map<String, Long> getEventStatistics(LocalDateTime start, LocalDateTime end) {
        Instant startInstant = start.atZone(ZoneId.systemDefault()).toInstant();
        Instant endInstant = end.atZone(ZoneId.systemDefault()).toInstant();

        Map<String, Long> stats = new HashMap<>();

        // Общее количество событий
        long totalEvents = userEventRepository.countByTimestampBetween(startInstant, endInstant);
        stats.put("totalEvents", totalEvents);

        // Количество по типам
        String[] eventTypes = {"LOGIN", "LOGOUT", "PAYMENT_CREATED", "PAYMENT_COMPLETED", "PAYMENT_FAILED"};
        for (String type : eventTypes) {
            long count = userEventRepository.countByEventTypeAndTimestampBetween(type, startInstant, endInstant);
            stats.put(type, count);
        }

        // Уникальные пользователи
        stats.put("uniqueUsers", getUniqueUsersCount(startInstant, endInstant));

        return stats;
    }

    @Override
    public List<UserEvent> getRecentEvents(int limit) {
        return userEventRepository.findTop10ByOrderByTimestampDesc()
                .stream()
                .limit(limit)
                .collect(Collectors.toList());
    }

    @Override
    public void cleanupOldEvents(LocalDateTime cutoffDate) {
        Instant cutoffInstant = cutoffDate.atZone(ZoneId.systemDefault()).toInstant();
        userEventRepository.deleteByTimestampBefore(cutoffInstant);
        log.info("Cleaned up events before {}", cutoffDate);
    }

    @Override
    public String exportEvents(LocalDateTime start, LocalDateTime end, String format) {
        // TODO: Реализация экспорта
        throw new UnsupportedOperationException("Export not implemented yet");
    }

    private String getClientIp() {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private Map<String, Object> extractDeviceInfo(HttpServletRequest request) {
        Map<String, Object> deviceInfo = new HashMap<>();
        String userAgent = request.getHeader("User-Agent");

        if (userAgent != null) {
            deviceInfo.put("userAgent", userAgent);
            deviceInfo.put("isMobile", userAgent.toLowerCase().contains("mobile"));
            deviceInfo.put("isTablet", userAgent.toLowerCase().contains("tablet"));
            deviceInfo.put("browser", extractBrowser(userAgent));
            deviceInfo.put("os", extractOS(userAgent));
        }

        return deviceInfo;
    }

    private String extractBrowser(String userAgent) {
        if (userAgent.contains("Chrome") && !userAgent.contains("Edge")) return "Chrome";
        if (userAgent.contains("Firefox")) return "Firefox";
        if (userAgent.contains("Safari") && !userAgent.contains("Chrome")) return "Safari";
        if (userAgent.contains("Edge")) return "Edge";
        return "Unknown";
    }

    private String extractOS(String userAgent) {
        String ua = userAgent.toLowerCase();
        if (ua.contains("windows")) return "Windows";
        if (ua.contains("mac")) return "MacOS";
        if (ua.contains("linux")) return "Linux";
        if (ua.contains("android")) return "Android";
        if (ua.contains("ios") || ua.contains("iphone")) return "iOS";
        return "Unknown";
    }

    private long getUniqueUsersCount(Instant start, Instant end) {
        List<UserEvent> events = userEventRepository.findByTimestampBetween(start, end);
        return events.stream()
                .map(UserEvent::getUserId)
                .distinct()
                .count();
    }
}
