package com.klef.ms.sdp.certivexa.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;


import com.klef.ms.sdp.certivexa.entity.Validation;




public interface ValidationRepository
        extends JpaRepository<Validation, UUID> {

    List<Validation> findByCertificateId(UUID certificateId);
}