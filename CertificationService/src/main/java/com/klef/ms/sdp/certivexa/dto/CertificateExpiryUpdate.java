package com.klef.ms.sdp.certivexa.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CertificateExpiryUpdate {

    @NotNull(message = "Expiry date is required")
    private LocalDate expiryDate;
}
