package com.klef.ms.sdp.certivexa.dto;

import java.time.LocalDateTime;

import com.klef.ms.sdp.certivexa.entity.UserRole;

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
public class UserResponse {

    private Long userId;

    private String name;

    private String email;

    private String phoneNumber;

    private UserRole role;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}