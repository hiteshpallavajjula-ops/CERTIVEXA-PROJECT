package com.klef.ms.sdp.certivexa.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.klef.ms.sdp.certivexa.entity.ApplicationStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;



@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationResponse {

    private UUID applicationId;
    private Long userId;
    private String courseName;
    private LocalDate applicationDate;
    private ApplicationStatus status;
}