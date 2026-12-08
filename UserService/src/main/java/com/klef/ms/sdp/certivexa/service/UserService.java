package com.klef.ms.sdp.certivexa.service;

import java.util.List;

import com.klef.ms.sdp.certivexa.dto.UserLoginRequest;
import com.klef.ms.sdp.certivexa.dto.UserLoginResponse;
import com.klef.ms.sdp.certivexa.dto.UserRequest;
import com.klef.ms.sdp.certivexa.dto.UserResponse;
import com.klef.ms.sdp.certivexa.dto.UserUpdateRequest;

public interface UserService {

    UserResponse registerUser(UserRequest request);
    
    UserLoginResponse loginUser(UserLoginRequest request);

    UserResponse getUserById(Long userId);

    List<UserResponse> getAllUsers();

    UserResponse updateUser(Long userId, UserUpdateRequest request);

    String deleteUser(Long userId);
    
    
}