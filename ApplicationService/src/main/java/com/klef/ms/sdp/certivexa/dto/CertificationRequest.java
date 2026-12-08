package com.klef.ms.sdp.certivexa.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CertificationRequest {

    private Long userId;
    private String courseName;
    private LocalDate issueDate;
    private LocalDate expiryDate;
}