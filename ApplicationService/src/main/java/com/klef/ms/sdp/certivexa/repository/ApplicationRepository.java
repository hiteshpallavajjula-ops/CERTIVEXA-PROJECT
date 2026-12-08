package com.klef.ms.sdp.certivexa.repository;

import com.klef.ms.sdp.certivexa.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ApplicationRepository extends JpaRepository<Application, UUID> {

    List<Application> findByUserId(Long userId);
}