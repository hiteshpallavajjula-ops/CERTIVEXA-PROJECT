package com.klef.ms.sdp.certivexa.dto;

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
public class ApplicationStatusUpdate {

    private ApplicationStatus status;
}