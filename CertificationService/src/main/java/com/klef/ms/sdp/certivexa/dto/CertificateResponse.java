package com.klef.ms.sdp.certivexa.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.klef.ms.sdp.certivexa.entity.CertificateStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CertificateResponse {
	
	private UUID certificateId;

    private Long userId;

    private String courseName;

    private LocalDate issueDate;

    private LocalDate expiryDate;

    private String certificateHash;

    private String digitalSignature;

    private CertificateStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}
