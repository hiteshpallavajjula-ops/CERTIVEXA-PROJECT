package com.klef.ms.sdp.certivexa.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.klef.ms.sdp.certivexa.entity.UserRole;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserLoginResponse {

    

    private Long userId;

    private String name;

    private String email;

    private UserRole role;
    
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String token;
    
    private String phoneNumber;
}