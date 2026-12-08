package com.klef.ms.sdp.certivexa.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.klef.ms.sdp.certivexa.dto.ValidationRequest;
import com.klef.ms.sdp.certivexa.dto.ValidationResponse;
import com.klef.ms.sdp.certivexa.entity.Validation;
import com.klef.ms.sdp.certivexa.service.ValidationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/certivexa/validation")
@RequiredArgsConstructor
public class ValidationController {

    private final ValidationService validationService;
    
    @GetMapping("/")
    public String demo() {
    	return "Welcome to Certivexa Validation Service";
    }
    // Verify certificate
    @PostMapping("/verify")
    public ResponseEntity<ValidationResponse> validateCertificate(
            @Valid @RequestBody ValidationRequest request) {

        return ResponseEntity.ok(
                validationService.validateCertificate(request)
        );
    }

    // Get all validation records
    @GetMapping("/all")
    public ResponseEntity<List<Validation>> getAllRecords() {

        return ResponseEntity.ok(
                validationService.getAllValidationRecords()
        );
    }

    // Get validation record by ID
    @GetMapping("/{validationId}")
    public ResponseEntity<Validation> getRecordById(
            @PathVariable UUID validationId) {

        return ResponseEntity.ok(
                validationService.getValidationRecordById(validationId)
        );
    }

    // Get validation history by certificate ID
    @GetMapping("/certificate/{certificateId}")
    public ResponseEntity<List<Validation>> getHistory(
            @PathVariable UUID certificateId) {

        return ResponseEntity.ok(
                validationService.getValidationHistoryByCertificateId(certificateId)
        );
    }
}