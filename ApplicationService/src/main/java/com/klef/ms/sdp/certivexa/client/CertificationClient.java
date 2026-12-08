package com.klef.ms.sdp.certivexa.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.klef.ms.sdp.certivexa.dto.CertificationRequest;
import com.klef.ms.sdp.certivexa.dto.CertificationResponse;

@FeignClient(name = "CertificationService", configuration = UserClientConfig.class)
public interface CertificationClient {

    @PostMapping("/certivexa/certification/create")
    CertificationResponse createCertificate(
            @RequestBody CertificationRequest request);
}