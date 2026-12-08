package com.klef.ms.sdp.certivexa.service;

import java.util.List;
import java.util.UUID;

import com.klef.ms.sdp.certivexa.dto.ApplicationRequest;
import com.klef.ms.sdp.certivexa.dto.ApplicationResponse;
import com.klef.ms.sdp.certivexa.dto.ApplicationStatusUpdate;

public interface ApplicationService {

    ApplicationResponse createApplication(
            ApplicationRequest request);

    ApplicationResponse getApplicationById(UUID id);

    List<ApplicationResponse> getAllApplications();

    List<ApplicationResponse> getApplicationsByUserId(Long userId);

    ApplicationResponse updateApplication(
            UUID id,
            ApplicationRequest request);

    ApplicationResponse updateApplicationStatus(
            UUID id,
            ApplicationStatusUpdate request);

    void deleteApplication(UUID id);
}