package com.jansamadhan.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "audit_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String userId;
    private String action;
    private String entityType;
    private String entityId;
    private String ipAddress;

    @Column(columnDefinition = "TEXT")
    private String details;

    private Instant performedAt;
}
