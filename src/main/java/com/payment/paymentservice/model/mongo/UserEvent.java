package com.payment.paymentservice.model.mongo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.Map;

@Document(collection = "user_events")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@CompoundIndex(def = "{'user_id': 1, 'timestamp': -1}", name = "user_timestamp_idx")
@CompoundIndex(def = "{'event_type': 1, 'timestamp': -1}", name = "type_timestamp_idx")
public class UserEvent {

    @Id
    private String id;

    @Indexed
    @Field("user_id")
    private Long userId;

    @Indexed
    @Field("keycloak_id")
    private String keycloakId;

    @Indexed
    @Field("event_type")
    private String eventType;

    @Field("event_subtype")
    private String eventSubtype;

    @Field("event_data")
    private Map<String, Object> eventData;

    @Field("metadata")
    private Map<String, Object> metadata;

    @Indexed
    @Field("session_id")
    private String sessionId;

    @Field("ip_address")
    private String ipAddress;

    @Field("user_agent")
    private String userAgent;

    @Field("device_info")
    private Map<String, Object> deviceInfo;

    @Field("location")
    private Map<String, Object> location;

    @Indexed
    @Field("timestamp")
    @Builder.Default
    private Instant timestamp = Instant.now();

    @Field("duration_ms")
    private Long durationMs;

    @Field("success")
    @Builder.Default
    private boolean success = true;

    @Field("error_code")
    private String errorCode;

    @Field("error_message")
    private String errorMessage;

    @Field("correlation_id")
    private String correlationId;

    @Indexed(expireAfterSeconds = 7776000)
    @Field("expire_at")
    private Instant expireAt;

    // Статические методы для удобства
    public static UserEvent create(Long userId, String eventType, Map<String, Object> eventData) {
        return UserEvent.builder()
                .userId(userId)
                .eventType(eventType)
                .eventData(eventData)
                .timestamp(Instant.now())
                .expireAt(Instant.now().plusSeconds(7776000))
                .build();
    }

    public static UserEvent createError(Long userId, String eventType, String errorCode, String errorMessage) {
        return UserEvent.builder()
                .userId(userId)
                .eventType(eventType)
                .success(false)
                .errorCode(errorCode)
                .errorMessage(errorMessage)
                .timestamp(Instant.now())
                .expireAt(Instant.now().plusSeconds(7776000))
                .build();
    }
}

