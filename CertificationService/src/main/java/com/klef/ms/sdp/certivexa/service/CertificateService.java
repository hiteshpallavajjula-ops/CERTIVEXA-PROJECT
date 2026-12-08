package com.klef.ms.sdp.certivexa.service;

import java.util.List;
import java.util.UUID;

import com.klef.ms.sdp.certivexa.dto.CertificateRequest;
import com.klef.ms.sdp.certivexa.dto.CertificateResponse;
import com.klef.ms.sdp.certivexa.dto.CertificateValidationResponse;

public interface CertificateService {

	CertificateResponse createCertificate(CertificateRequest request);
	
	CertificateResponse getCertificateById(UUID certificateId);
	
	List<CertificateResponse> getAllCertificates();
	
	List<CertificateResponse> getCertificatesByUserId(Long userId);
	
	CertificateResponse updateCertificate(UUID certificateId, CertificateRequest request);
	
	void deleteCertificate(UUID certificateId);

	CertificateResponse updateExpiryDate(UUID certificateId, java.time.LocalDate expiryDate);

	CertificateResponse revokeCertificate(UUID certificateId);
	
	// specified for validation purpose only
	CertificateValidationResponse getCertificateForValidation(UUID certificateId);
	
}
