package com.payment.paymentservice.model.mongo;


import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.Map;

@Document(collection = "audit_logs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {

    @Id
    private String id;

    @Indexed
    @Field("action")
    private String action; // CREATE, UPDATE, DELETE, LOGIN, etc.

    @Field("entity_type")
    private String entityType; // USER, PAYMENT, DOCUMENT

    @Field("entity_id")
    private String entityId;

    @Indexed
    @Field("user_id")
    private Long userId;

    @Field("username")
    private String username;

    @Field("ip_address")
    private String ipAddress;

    @Field("user_agent")
    private String userAgent;

    @Field("old_values")
    private Map<String, Object> oldValues;

    @Field("new_values")
    private Map<String, Object> newValues;

    @Field("timestamp")
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    @Field("success")
    @Builder.Default
    private boolean success = true;

    @Field("error_message")
    private String errorMessage;
}
