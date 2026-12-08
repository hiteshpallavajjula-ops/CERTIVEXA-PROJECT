package com.klef.ms.sdp.certivexa.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.klef.ms.sdp.certivexa.dto.ApplicationRequest;
import com.klef.ms.sdp.certivexa.dto.ApplicationResponse;
import com.klef.ms.sdp.certivexa.dto.ApplicationStatusUpdate;

import com.klef.ms.sdp.certivexa.service.ApplicationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/certivexa/application")
@RequiredArgsConstructor
public class ApplicationServiceController {

    private final ApplicationService applicationService;

    // CHECK SERVICE STATUS
    @GetMapping("/")
    public ResponseEntity<String> running() {
        return ResponseEntity.ok("Application Service is running");
    }

    // CREATE APPLICATION
    @PostMapping("/create")
    public ResponseEntity<ApplicationResponse> createApplication(
            @RequestBody ApplicationRequest request) {

        ApplicationResponse response =
                applicationService.createApplication(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    
    @GetMapping("/allapplications")
    public ResponseEntity<List<ApplicationResponse>> getAllApplications() {

        return ResponseEntity.ok(
                applicationService.getAllApplications());
    }

    // GET APPLICATION BY ID
    @GetMapping("/application/{id}")
    public ResponseEntity<ApplicationResponse> getApplicationById(
            @PathVariable UUID id) {

        return ResponseEntity.ok(
                applicationService.getApplicationById(id));
    }

    // GET APPLICATIONS BY USER ID
    @GetMapping("/userapplications/{id}")
    public ResponseEntity<List<ApplicationResponse>> getApplicationsByUserId(
            @PathVariable("id") Long userId) {

        return ResponseEntity.ok(
                applicationService.getApplicationsByUserId(userId));
    }

    // UPDATE APPLICATION DETAILS
    @PutMapping("/update/{id}")
    public ResponseEntity<ApplicationResponse> updateApplication(
            @PathVariable UUID id,
            @RequestBody ApplicationRequest request) {

        return ResponseEntity.ok(
                applicationService.updateApplication(id, request));
    }

    // UPDATE APPLICATION STATUS (ADMIN ONLY)
    @PutMapping("/update-status/{id}")
    public ResponseEntity<ApplicationResponse> updateApplicationStatus(
            @PathVariable UUID id,
            @RequestBody ApplicationStatusUpdate request) {

        return ResponseEntity.ok(
                applicationService.updateApplicationStatus(id, request));
    }

    // DELETE APPLICATION
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteApplication(
            @PathVariable UUID id) {

        applicationService.deleteApplication(id);

        return ResponseEntity.ok("Application deleted successfully");
    }
}