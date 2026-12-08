package com.klef.ms.sdp.certivexa.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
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
public class UserRequest {
	
	@NotBlank(message = "Name is Required")
    private String name;

	@Email(message = "Invalid Email")
    @NotBlank(message = "Email is required")
    private String email;

	@NotBlank(message = "Password is required")
    private String password;

    @Pattern(regexp = "^[6-9]\\d{9}$",message = "Invalid Contact Number")
    private String phoneNumber;
}