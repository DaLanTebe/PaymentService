package com.payment.paymentservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventDto {

    private Long userId;
    private String keycloakId;
    private String eventType;
    private String eventSubtype;
    private Map<String, Object> eventData;
    private Map<String, Object> metadata;
    private String sessionId;
    private String ipAddress;
    private String userAgent;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;

    private Long durationMs;

    @Builder.Default
    private boolean success = true;
    private String errorCode;
    private String errorMessage;
    private String correlationId;
}
