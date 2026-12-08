package com.klef.ms.sdp.certivexa.repository;


import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;


import com.klef.ms.sdp.certivexa.entity.Certificate;


public interface CertificateRepository extends JpaRepository<Certificate, UUID> {
	
	List<Certificate> findByUserId(Long userId);
}
