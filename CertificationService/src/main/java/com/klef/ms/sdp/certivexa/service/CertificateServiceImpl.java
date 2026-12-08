package com.klef.ms.sdp.certivexa.service;


import java.security.PrivateKey;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.klef.ms.sdp.certivexa.client.UserClient;
import com.klef.ms.sdp.certivexa.dto.CertificateRequest;
import com.klef.ms.sdp.certivexa.dto.CertificateResponse;
import com.klef.ms.sdp.certivexa.dto.CertificateValidationResponse;
import com.klef.ms.sdp.certivexa.entity.Certificate;
import com.klef.ms.sdp.certivexa.entity.CertificateStatus;
import com.klef.ms.sdp.certivexa.exception.ResourceNotFoundException;
import com.klef.ms.sdp.certivexa.repository.CertificateRepository;
import com.klef.ms.sdp.certivexa.util.DigitalSignatureUtil;
import com.klef.ms.sdp.certivexa.util.HashUtil;
import com.klef.ms.sdp.certivexa.util.RSAKeyUtil;

import lombok.RequiredArgsConstructor;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

@Service
@RequiredArgsConstructor
public class CertificateServiceImpl implements CertificateService{

	@Autowired
	private final CertificateRepository repo;

	private final UserClient userClient;
	
	@Value("${certivexa.security.private-key}")
	private String privateKeyString;
	
	@Value("${certivexa.security.public-key}")
	private String publicKeyString;
	
	
	
	@Override
	@CircuitBreaker(name = "UserService", fallbackMethod = "userServiceFallback")
	public CertificateResponse createCertificate(CertificateRequest request) {

		if (request == null) {
			throw new IllegalArgumentException("Certificate request is required");
		}

		validateUser(request.getUserId());
		
		// 1. Generate unique certificate ID
		UUID certificateId = UUID.randomUUID();
		
		
		
		System.out.println("issuedate: "+request.getIssueDate());
		System.out.println("expirydate: "+request.getExpiryDate());
		CertificateStatus status = calculateCertificateStatus(request.getIssueDate(),request.getExpiryDate());
        
		Certificate certificate = Certificate.builder()
									.certificateId(certificateId)
									.userId(request.getUserId())
									.courseName(request.getCourseName())
									.issueDate(request.getIssueDate())
									.expiryDate(request.getExpiryDate())
									.status(status)
									.build();
		
		certificate.setCertificateHash(generateCertificateHash(certificate));
		
		PrivateKey privateKey =
	            RSAKeyUtil.getPrivateKey(privateKeyString);
		
		certificate.setDigitalSignature(generateDigitalSignature(certificate, privateKey));
		
		Certificate  savedCertificate = repo.save(certificate);
		
		return mapToResponse(savedCertificate);
	}

	private void validateUser(Long userId) {
		if (userId == null) {
			throw new IllegalArgumentException("User ID is required");
		}

		try {
			userClient.getUserById(userId);
		} catch (feign.FeignException.NotFound ex) {
			throw new ResourceNotFoundException(
					"User not found with ID: " + userId);
		}
	}

	public CertificateResponse userServiceFallback(
			CertificateRequest request, Throwable throwable) {
		System.out.println("User Service is unavailable. Circuit breaker fallback executed.");
		throw new IllegalStateException(
				"User Service is temporarily unavailable", throwable);
	}

	public CertificateResponse userServiceUpdateFallback(
			UUID certificateId, CertificateRequest request, Throwable throwable) {
		System.out.println("User Service is unavailable. Circuit breaker fallback executed.");
		throw new IllegalStateException(
				"User Service is temporarily unavailable", throwable);
	}

	@Override
	public CertificateResponse getCertificateById(UUID certificateId) {
		
		Certificate certificate = repo.findById(certificateId)
										.orElseThrow( () ->
												new RuntimeException(
														"Certificate not found with ID: "+certificateId)
												);
		return mapToResponse(certificate);
	}

	@Override
	public List<CertificateResponse> getAllCertificates() {
		
		return repo.findAll()
				.stream()
				.map(this::mapToResponse)
				.collect(Collectors.toList());
	}

	@Override
	public List<CertificateResponse> getCertificatesByUserId(Long userId) {
		
		return repo.findByUserId(userId)
				.stream()
				.map(this::mapToResponse)
				.collect(Collectors.toList());
	}

	@Override
	@CircuitBreaker(name = "UserService", fallbackMethod = "userServiceUpdateFallback")
	public CertificateResponse updateCertificate(UUID certificateId, CertificateRequest request) {

		if (request == null) {
			throw new IllegalArgumentException("Certificate request is required");
		}
		
		Certificate existingCertificate =
                repo.findById(certificateId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Certificate not found with ID: "
                                                + certificateId));
		
		LocalDate issueDate =
		        request.getIssueDate() != null
		                ? request.getIssueDate()
		                : existingCertificate.getIssueDate();

		LocalDate expiryDate =
		        request.getExpiryDate() != null
		                ? request.getExpiryDate()
		                : existingCertificate.getExpiryDate();

		CertificateStatus status =
		        calculateCertificateStatus(
		                issueDate,
		                expiryDate);

		if (request.getUserId() != null
				&& !request.getUserId().equals(existingCertificate.getUserId())) {
			validateUser(request.getUserId());
		}
		
		Certificate updatedCertificate = Certificate.builder()
	            .certificateId(existingCertificate.getCertificateId())
	            .userId(request.getUserId() != null
	                    ? request.getUserId()
	                    : existingCertificate.getUserId())
	            .courseName(request.getCourseName() != null
	                    ? request.getCourseName()
	                    : existingCertificate.getCourseName())
	            .issueDate(issueDate)
	            .expiryDate(expiryDate)
	            .status(status)
	            .build();
		
		updatedCertificate.setCertificateHash(generateCertificateHash(updatedCertificate));
		
		PrivateKey privatekey = RSAKeyUtil.getPrivateKey(privateKeyString);
		
		updatedCertificate.setDigitalSignature(generateDigitalSignature(updatedCertificate, privatekey));
		
		Certificate modifiedCertificate = repo.save(updatedCertificate);
		
		return mapToResponse(modifiedCertificate);
	}

	@Override
	public void deleteCertificate(UUID certificateId) {
		
		Certificate certificate =
                repo.findById(certificateId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Certificate not found with ID: "
                                                + certificateId));

        repo.delete(certificate);
		
	}

	@Override
	public CertificateResponse updateExpiryDate(UUID certificateId, LocalDate expiryDate) {
		Certificate certificate = repo.findById(certificateId)
				.orElseThrow(() -> new RuntimeException(
						"Certificate not found with ID: " + certificateId));

		if (expiryDate == null || expiryDate.isBefore(certificate.getIssueDate())) {
			throw new IllegalArgumentException(
					"Expiry date must be on or after the issue date");
		}
		if (certificate.getStatus() == CertificateStatus.REVOKED) {
			throw new IllegalStateException("A revoked certificate cannot be extended");
		}

		certificate.setExpiryDate(expiryDate);
		certificate.setStatus(calculateCertificateStatus(
				certificate.getIssueDate(), expiryDate));
		certificate.setCertificateHash(generateCertificateHash(certificate));
		certificate.setDigitalSignature(generateDigitalSignature(
				certificate, RSAKeyUtil.getPrivateKey(privateKeyString)));
		return mapToResponse(repo.save(certificate));
	}

	@Override
	public CertificateResponse revokeCertificate(UUID certificateId) {
		Certificate certificate = repo.findById(certificateId)
				.orElseThrow(() -> new RuntimeException(
						"Certificate not found with ID: " + certificateId));
		certificate.setStatus(CertificateStatus.REVOKED);
		return mapToResponse(repo.save(certificate));
	}
	
	private CertificateResponse mapToResponse(Certificate certificate) {

        return CertificateResponse.builder()
                .certificateId(certificate.getCertificateId())
                .userId(certificate.getUserId())
                .courseName(certificate.getCourseName())
                .issueDate(certificate.getIssueDate())
                .expiryDate(certificate.getExpiryDate())
                .certificateHash(certificate.getCertificateHash())
                .digitalSignature(shortenSignature(certificate.getDigitalSignature()))
                .status(certificate.getStatus())
                .createdAt(certificate.getCreatedAt())
                .updatedAt(certificate.getUpdatedAt())
                .build();
    }
	
	private String generateCertificateHash(Certificate certificate) {

	    return HashUtil.generateSHA256(generateCertificateData(certificate));
	}
	
	private String generateDigitalSignature(
	        Certificate certificate,
	        PrivateKey privateKey) {

	    return DigitalSignatureUtil.generateSignature(
	            generateCertificateData(certificate),
	            privateKey
	    );
	}
	
	private String generateCertificateData(Certificate certificate) {
		
		String certificateData =
	            certificate.getCertificateId() + "|" +
	            certificate.getUserId() + "|" +
	            certificate.getCourseName() + "|" +
	            certificate.getIssueDate() + "|" +
	            certificate.getExpiryDate();
		
		return certificateData;
	}
	
	private CertificateStatus calculateCertificateStatus(
	        LocalDate issueDate,
	        LocalDate expiryDate) {
		System.out.println("issuedate: "+issueDate);
		System.out.println("expirydate: "+expiryDate);

	    if (issueDate == null || expiryDate == null) {
	        throw new IllegalArgumentException(
	                "Issue date and expiry date are required");
	    }

	    if (expiryDate.isBefore(issueDate)) {
	        throw new IllegalArgumentException(
	                "Expiry date cannot be before issue date");
	    }

	    LocalDate today = LocalDate.now();

	    if (today.isBefore(issueDate)) {
	        return CertificateStatus.PENDING;
	    }

	    if (today.isAfter(expiryDate)) {
	        return CertificateStatus.EXPIRED;
	    }

	    return CertificateStatus.ACTIVE;
	}
	
	private String shortenSignature(String signature) {

	    if (signature == null || signature.length() <= 32) {
	        return signature;
	    }

	    return signature.substring(0, 16)
	            + "..."
	            + signature.substring(signature.length() - 16);
	}

	@Override
	public CertificateValidationResponse getCertificateForValidation(UUID certificateId) {
		
		Certificate certificate = repo.findById(certificateId)
	            .orElseThrow(() -> new RuntimeException("Certificate not found"));

	    return CertificateValidationResponse.builder()
	            .certificateId(certificate.getCertificateId())
	            .userId(certificate.getUserId())
	            .courseName(certificate.getCourseName())
	            .issueDate(certificate.getIssueDate())
	            .expiryDate(certificate.getExpiryDate())
	            .certificateHash(certificate.getCertificateHash())
	            .digitalSignature(certificate.getDigitalSignature())
	            .status(certificate.getStatus().name())
	            .build();
		
	}
	

}
