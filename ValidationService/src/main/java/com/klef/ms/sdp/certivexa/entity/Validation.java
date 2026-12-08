package com.klef.ms.sdp.certivexa.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UuidGenerator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "validation_records")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Validation {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(name = "validation_id", updatable = false, nullable = false)
    private UUID validationId;

    @Column(name = "certificate_id", nullable = false)
    private UUID certificateId;

    @Enumerated(EnumType.STRING)
    @Column(name = "validation_result", nullable = false)
    private ValidationResult validationResult;

    @Column(name = "hash_valid", nullable = false)
    private Boolean hashValid;

    @Column(name = "signature_valid", nullable = false)
    private Boolean signatureValid;

    @Column(name = "status_valid", nullable = false)
    private Boolean statusValid;

    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    @CreationTimestamp
    @Column(name = "validated_at", nullable = false, updatable = false)
    private LocalDateTime validatedAt;
}