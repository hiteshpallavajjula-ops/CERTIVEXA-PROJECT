package com.klef.ms.sdp.certivexa.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.klef.ms.sdp.certivexa.client.CertificationClient;
import com.klef.ms.sdp.certivexa.dto.CertificateValidationResponse;
import com.klef.ms.sdp.certivexa.dto.ValidationRequest;
import com.klef.ms.sdp.certivexa.dto.ValidationResponse;
import com.klef.ms.sdp.certivexa.entity.Validation;
import com.klef.ms.sdp.certivexa.entity.ValidationResult;
import com.klef.ms.sdp.certivexa.repository.ValidationRepository;
import com.klef.ms.sdp.certivexa.util.CertificateDataUtil;
import com.klef.ms.sdp.certivexa.util.HashUtil;
import com.klef.ms.sdp.certivexa.util.SignatureUtil;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

@Service
@RequiredArgsConstructor
public class ValidationServiceImpl implements ValidationService {

    private final ValidationRepository validationRepository;
    private final CertificateDataUtil certificateDataUtil;
    private final HashUtil hashUtil;
    private final SignatureUtil signatureUtil;
    private final CertificationClient certificationClient;

    @Override
    @CircuitBreaker(name = "CertificationService", fallbackMethod = "certificationServiceFallback")
    public ValidationResponse validateCertificate(ValidationRequest request) {

        List<String> failures = new ArrayList<>();

        // 1. Fetch trusted certificate from CertificationService
        CertificateValidationResponse certificate;

        try {
            certificate = certificationClient.getCertificateForValidation(
                    request.getCertificateId());
        } catch (FeignException.NotFound e) {
            throw new RuntimeException(
                    "Certificate not found: " + request.getCertificateId());
        }

        // 2. Compare submitted data with stored certificate
        boolean detailsMatch =
                request.getUserId().equals(certificate.getUserId())
                && request.getCourseName().equals(certificate.getCourseName())
                && request.getIssueDate().equals(certificate.getIssueDate())
                && request.getExpiryDate().equals(certificate.getExpiryDate());

        if (!detailsMatch) {
            failures.add("Submitted certificate details do not match records");
        }

        // 3. Reconstruct canonical data using trusted database values
        String certificateData = certificateDataUtil.generateCertificateData(
                certificate.getCertificateId(),
                certificate.getUserId(),
                certificate.getCourseName(),
                certificate.getIssueDate(),
                certificate.getExpiryDate()
        );

        // 4. Verify hash against trusted certificate hash
        String generatedHash = hashUtil.generateHash(certificateData);

        boolean hashValid = generatedHash.equalsIgnoreCase(
                certificate.getCertificateHash())
                && request.getCertificateHash().equalsIgnoreCase(
                        certificate.getCertificateHash());

        if (!hashValid) {
            failures.add("Certificate hash mismatch");
        }

     // 5. Verify digital signature

     // Verify the signature stored in CertificationService
     boolean cryptographicSignatureValid =
             signatureUtil.verifySignature(
                     certificateData,
                     certificate.getDigitalSignature()
             );

     // Compare the submitted signature with the stored signature
     boolean submittedSignatureMatches =
             request.getDigitalSignature() != null
             && request.getDigitalSignature().equals(
                     certificate.getDigitalSignature()
             );

     // Final signature validation
     boolean signatureValid =
             cryptographicSignatureValid && submittedSignatureMatches;

     if (!cryptographicSignatureValid) {
         failures.add("RSA digital signature verification failed");
     }

     if (!submittedSignatureMatches) {
         failures.add("Submitted signature does not match stored signature");
     }

        // 6. Check certificate status
        boolean statusValid =
                "ACTIVE".equalsIgnoreCase(certificate.getStatus())
                && certificate.getExpiryDate() != null
                && !LocalDate.now().isAfter(certificate.getExpiryDate());

        if (!statusValid) {
            failures.add("Certificate is expired, revoked, pending, or inactive");
        }

        // 7. Determine result
        boolean isValid = detailsMatch && hashValid
                && signatureValid && statusValid;

        ValidationResult result = isValid
                ? ValidationResult.VALID
                : ValidationResult.INVALID;

        String message = isValid
                ? "Certificate is valid"
                : String.join(", ", failures);

        // 8. Save validation history
        Validation record = Validation.builder()
                .certificateId(certificate.getCertificateId())
                .validationResult(result)
                .hashValid(hashValid)
                .signatureValid(signatureValid)
                .statusValid(statusValid)
                .failureReason(isValid ? null : message)
                .validatedAt(LocalDateTime.now())
                .build();

        Validation savedRecord = validationRepository.save(record);

        // 9. Return response
        return ValidationResponse.builder()
                .validationId(savedRecord.getValidationId())
                .certificateId(savedRecord.getCertificateId())
                .validationResult(savedRecord.getValidationResult())
                .hashValid(savedRecord.getHashValid())
                .signatureValid(savedRecord.getSignatureValid())
                .statusValid(savedRecord.getStatusValid())
                .message(message)
                .validatedAt(savedRecord.getValidatedAt())
                .build();
    }

    public ValidationResponse certificationServiceFallback(
            ValidationRequest request, Throwable throwable) {
        System.out.println("Certification Service is unavailable. Circuit breaker fallback executed.");
        throw new IllegalStateException(
                "Certification Service is temporarily unavailable", throwable);
    }

    @Override
    public Validation saveValidationRecord(Validation record) {
        return validationRepository.save(record);
    }

    @Override
    public Validation getValidationRecordById(UUID validationId) {
        return validationRepository.findById(validationId)
                .orElseThrow(() -> new RuntimeException(
                        "Validation record not found: " + validationId));
    }

    @Override
    public List<Validation> getAllValidationRecords() {
        return validationRepository.findAll();
    }

    @Override
    public List<Validation> getValidationHistoryByCertificateId(
            UUID certificateId) {
        return validationRepository.findByCertificateId(certificateId);
    }
}