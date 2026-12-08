package com.klef.ms.sdp.certivexa.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.klef.ms.sdp.certivexa.entity.ValidationResult;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationResponse {

    private UUID validationId;

    private UUID certificateId;

    private ValidationResult validationResult;

    private Boolean hashValid;

    private Boolean signatureValid;

    private Boolean statusValid;

    private String message;

    private LocalDateTime validatedAt;
}