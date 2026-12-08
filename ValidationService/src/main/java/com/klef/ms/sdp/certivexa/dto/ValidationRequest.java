package com.klef.ms.sdp.certivexa.dto;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationRequest {

    @NotNull(message = "Certificate ID is required")
    private UUID certificateId;

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotBlank(message = "Course name is required")
    @Size(max = 255, message = "Course name cannot exceed 255 characters")
    private String courseName;

    @NotNull(message = "Issue date is required")
    @PastOrPresent(message = "Issue date cannot be in the future")
    private LocalDate issueDate;

    @NotNull(message = "Expiry date is required")
    private LocalDate expiryDate;

    @NotBlank(message = "Certificate hash is required")
    @Size(min = 64, max = 64, message = "Certificate hash must be 64 characters")
    private String certificateHash;

    @NotBlank(message = "Digital signature is required")
    private String digitalSignature;
}