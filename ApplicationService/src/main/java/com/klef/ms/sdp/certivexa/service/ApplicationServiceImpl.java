package com.klef.ms.sdp.certivexa.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

import com.klef.ms.sdp.certivexa.client.CertificationClient;
import com.klef.ms.sdp.certivexa.client.UserClient;
import com.klef.ms.sdp.certivexa.dto.ApplicationRequest;
import com.klef.ms.sdp.certivexa.dto.ApplicationResponse;
import com.klef.ms.sdp.certivexa.dto.ApplicationStatusUpdate;
import com.klef.ms.sdp.certivexa.dto.CertificationRequest;
import com.klef.ms.sdp.certivexa.dto.UserResponse;
import com.klef.ms.sdp.certivexa.entity.Application;
import com.klef.ms.sdp.certivexa.entity.ApplicationStatus;

import com.klef.ms.sdp.certivexa.exception.ResourceNotFoundException;

import com.klef.ms.sdp.certivexa.repository.ApplicationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ApplicationServiceImpl implements ApplicationService {

    private final ApplicationRepository applicationRepository;
    
    private final UserClient userClient;
    
    private final CertificationClient certificationClient;
    
    

    // CREATE APPLICATION
    @Override
    @CircuitBreaker(name = "UserService", fallbackMethod = "userServiceFallback")
    public ApplicationResponse createApplication(
            ApplicationRequest request) {
    	UUID id = UUID.randomUUID() ;
        if (request == null ||
            request.getUserId() == null ||
            request.getCourseName() == null ||
            request.getCourseName().isBlank()) {

            throw new IllegalArgumentException(
                    "User ID and course name are required");
        }
        
        UserResponse user;

        try {
            user = userClient.getUserById(request.getUserId());
        } catch (feign.FeignException.NotFound ex) {
            throw new ResourceNotFoundException(
                    "User not found with ID: " + request.getUserId());
        }

        if (user == null || user.getUserId() == null) {
            throw new ResourceNotFoundException(
                    "User not found with ID: " + request.getUserId()
            );
        }
        
        Application application = Application.builder()
                .applicationId(id)
                .userId(user.getUserId())
                .courseName(request.getCourseName())
                .applicationDate(LocalDate.now())
                .status(ApplicationStatus.PENDING)
                .build();

        Application savedApplication =
                applicationRepository.save(application);

        
        
        
        return mapToResponseDTO(savedApplication);
    }
    
    

    // GET APPLICATION BY ID
    @Override
    @Transactional(readOnly = true)
    public ApplicationResponse getApplicationById(UUID id) {

        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Application not found with ID: " + id));

        return mapToResponseDTO(application);
    }

    // GET ALL APPLICATIONS (ADMIN USE)
    @Override
    @Transactional(readOnly = true)
    public List<ApplicationResponse> getAllApplications() {

        return applicationRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    // GET APPLICATIONS BY USER ID
    @Override
    @Transactional(readOnly = true)
    public List<ApplicationResponse> getApplicationsByUserId(Long userId) {

        return applicationRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    // UPDATE APPLICATION DETAILS
    @Override
    public ApplicationResponse updateApplication(
            UUID id,
            ApplicationRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Update request cannot be null");
        }

        Application existingApplication =
                applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Application not found with ID: " + id));

        // Only pending applications can have their details updated
        if (existingApplication.getStatus() != ApplicationStatus.PENDING) {
            throw new IllegalStateException(
                    "Only PENDING applications can be updated");
        }

        // Preserve existing values if fields are not provided
        Application updatedApplication = Application.builder()
                .applicationId(existingApplication.getApplicationId())
                .userId(existingApplication.getUserId())
                .courseName(
                        request.getCourseName() != null &&
                        !request.getCourseName().isBlank()
                                ? request.getCourseName()
                                : existingApplication.getCourseName())
                .applicationDate(existingApplication.getApplicationDate())
                .status(existingApplication.getStatus())
                .build();

        Application savedApplication =
                applicationRepository.save(updatedApplication);

        return mapToResponseDTO(savedApplication);
    }

    // UPDATE APPLICATION STATUS (ADMIN USE)
    @Override
    @CircuitBreaker(name = "CertificationService", fallbackMethod = "certificationServiceFallback")
    public ApplicationResponse updateApplicationStatus(
            UUID id,
            ApplicationStatusUpdate request) {

        if (request == null || request.getStatus() == null) {
            throw new IllegalArgumentException(
                    "Application status is required");
        }

        Application existingApplication =
                applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Application not found with ID: " + id));

        // Prevent changing an already processed application
        if (existingApplication.getStatus() != ApplicationStatus.PENDING) {
            throw new IllegalStateException(
                    "Only PENDING applications can be approved or rejected");
        }

        // Only APPROVED or REJECTED are valid target statuses
        if (request.getStatus() != ApplicationStatus.APPROVED &&
            request.getStatus() != ApplicationStatus.REJECTED) {

            throw new IllegalArgumentException(
                    "Status must be APPROVED or REJECTED");
        }

        Application updatedApplication = Application.builder()
                .applicationId(existingApplication.getApplicationId())
                .userId(existingApplication.getUserId())
                .courseName(existingApplication.getCourseName())
                .applicationDate(existingApplication.getApplicationDate())
                .status(request.getStatus())
                .build();

        Application savedApplication =
                applicationRepository.save(updatedApplication);
        
     // Generate certificate only when application is APPROVED
        if (savedApplication.getStatus() == ApplicationStatus.APPROVED) {

            CertificationRequest certificateRequest =
                    new CertificationRequest();

            certificateRequest.setUserId(savedApplication.getUserId());
            certificateRequest.setCourseName(savedApplication.getCourseName());

            // Set certificate dates
            LocalDate issueDate = LocalDate.now();

            certificateRequest.setIssueDate(issueDate);
            certificateRequest.setExpiryDate(issueDate.plusYears(3));

            // Call CertificationService through Feign + Eureka
            certificationClient.createCertificate(certificateRequest);
        }

        return mapToResponseDTO(savedApplication);
    }

    public ApplicationResponse userServiceFallback(
            ApplicationRequest request, Throwable throwable) {
        System.out.println("User Service is unavailable. Circuit breaker fallback executed.");
        throw new IllegalStateException(
                "User Service is temporarily unavailable", throwable);
    }

    public ApplicationResponse certificationServiceFallback(
            UUID id, ApplicationStatusUpdate request, Throwable throwable) {
        System.out.println("Certification Service is unavailable. Circuit breaker fallback executed.");
        throw new IllegalStateException(
                "Certification Service is temporarily unavailable", throwable);
    }

    // DELETE APPLICATION
    @Override
    public void deleteApplication(UUID id) {

        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Application not found with ID: " + id));

        applicationRepository.delete(application);
    }

    // ENTITY TO RESPONSE DTO MAPPING
    private ApplicationResponse mapToResponseDTO(
            Application application) {

        return ApplicationResponse.builder()
                .applicationId(application.getApplicationId())
                .userId(application.getUserId())
                .courseName(application.getCourseName())
                .applicationDate(application.getApplicationDate())
                .status(application.getStatus())
                .build();
    }

	
}