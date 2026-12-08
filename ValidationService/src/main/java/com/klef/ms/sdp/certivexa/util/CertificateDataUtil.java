package com.klef.ms.sdp.certivexa.util;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.stereotype.Component;

@Component
public class CertificateDataUtil {

    public String generateCertificateData(
            UUID certificateId,
            Long userId,
            String courseName,
            LocalDate issueDate,
            LocalDate expiryDate) {

        return certificateId + "|" +
               userId + "|" +
               courseName + "|" +
               issueDate + "|" +
               expiryDate;
    }
}