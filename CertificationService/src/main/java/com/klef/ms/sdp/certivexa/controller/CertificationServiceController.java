package com.klef.ms.sdp.certivexa.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klef.ms.sdp.certivexa.dto.CertificateRequest;
import com.klef.ms.sdp.certivexa.dto.CertificateResponse;
import com.klef.ms.sdp.certivexa.dto.CertificateValidationResponse;
import com.klef.ms.sdp.certivexa.dto.CertificateExpiryUpdate;
import com.klef.ms.sdp.certivexa.service.CertificateService;


import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@Validated
@RequestMapping("/certivexa/certification")
public class CertificationServiceController {
	
	@Autowired
	private CertificateService service;
	
	@GetMapping("/")
	public String demo() {
	
		return "Welcome to Certivexa Certification Service";
	}
	
	@PostMapping("/create")
	public ResponseEntity<CertificateResponse> createCertificate(@Valid @RequestBody CertificateRequest request) {
		
		return new ResponseEntity<>(service.createCertificate(request),HttpStatus.CREATED);		
		
	}
	
	@GetMapping("/allcertificates")
	public ResponseEntity<List<CertificateResponse>> allCertificates() {
		
		return ResponseEntity.ok(service.getAllCertificates());
	}
	
	@GetMapping("/certificate/{id}")
	public ResponseEntity<CertificateResponse> certificateById(@PathVariable UUID id) {
		
		return  ResponseEntity.ok(service.getCertificateById(id));
	}
	
	
	@GetMapping("/usercertificates/{id}")
	public ResponseEntity<List<CertificateResponse>> userCertificatesById(@PathVariable Long id) {
		
		return ResponseEntity.ok(service.getCertificatesByUserId(id));
	}
	
	@PutMapping("/update/{id}")
	public ResponseEntity<CertificateResponse> updateCertificate(@PathVariable UUID id, @Valid @RequestBody CertificateRequest request) {
		
		return ResponseEntity.ok(service.updateCertificate(id, request));
	}
	
	@DeleteMapping("/delete/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<String> deleteCertificate(@PathVariable UUID id) {
		
		service.deleteCertificate(id);
		return ResponseEntity.ok("Certificate deleted Successfully.");
	}

	@PutMapping("/admin/{id}/expiry")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<CertificateResponse> updateExpiryDate(
			@PathVariable UUID id,
			@Valid @RequestBody CertificateExpiryUpdate request) {
		return ResponseEntity.ok(
				service.updateExpiryDate(id, request.getExpiryDate()));
	}

	@PutMapping("/admin/{id}/revoke")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<CertificateResponse> revokeCertificate(
			@PathVariable UUID id) {
		return ResponseEntity.ok(service.revokeCertificate(id));
	}
	
	
	@GetMapping("/internal/validate/{certificateId}")
	public ResponseEntity<CertificateValidationResponse> getCertificateForValidation(
	        @PathVariable UUID certificateId) {

	    return ResponseEntity.ok(
	            service.getCertificateForValidation(certificateId)
	    );
	}
	
	
	
	
	
	
	
	
	
	
	
	
	

}
