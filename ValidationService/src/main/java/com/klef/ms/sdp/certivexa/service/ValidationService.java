package com.klef.ms.sdp.certivexa.service;

import java.util.List;
import java.util.UUID;

import com.klef.ms.sdp.certivexa.dto.ValidationRequest;
import com.klef.ms.sdp.certivexa.dto.ValidationResponse;
import com.klef.ms.sdp.certivexa.entity.Validation;


public interface ValidationService {

    ValidationResponse validateCertificate(ValidationRequest request);

    Validation saveValidationRecord(Validation record);

    Validation getValidationRecordById(UUID validationId);

    List<Validation> getAllValidationRecords();

    List<Validation> getValidationHistoryByCertificateId(UUID certificateId);
}