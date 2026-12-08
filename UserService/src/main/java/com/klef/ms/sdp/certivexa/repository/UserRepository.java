package com.klef.ms.sdp.certivexa.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klef.ms.sdp.certivexa.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    // Find a user by email 
    Optional<User> findByEmail(String email);
    
    Optional<User> findByEmailAndPassword(String email,String Password);

    // Check whether an email is already registered
    boolean existsByEmail(String email);
}