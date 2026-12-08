package com.klef.ms.sdp.certivexa.client;

import java.util.UUID;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.klef.ms.sdp.certivexa.dto.CertificateValidationResponse;

@FeignClient(name = "CertificationService")
public interface CertificationClient {

    @GetMapping("/certivexa/certification/internal/validate/{certificateId}")
    CertificateValidationResponse getCertificateForValidation(
            @PathVariable UUID certificateId);
}