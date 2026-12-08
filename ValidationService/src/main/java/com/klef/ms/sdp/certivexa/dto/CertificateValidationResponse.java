package com.klef.ms.sdp.certivexa.dto;

import java.time.LocalDate;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CertificateValidationResponse {

    private UUID certificateId;

    private Long userId;

    private String courseName;
    
    private LocalDate issueDate;

    private LocalDate expiryDate;

    private String certificateHash;

    private String digitalSignature;

    private String status;
}