package com.klef.ms.sdp.certivexa.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


import com.klef.ms.sdp.certivexa.dto.UserLoginRequest;
import com.klef.ms.sdp.certivexa.dto.UserLoginResponse;
import com.klef.ms.sdp.certivexa.dto.UserRequest;
import com.klef.ms.sdp.certivexa.dto.UserResponse;
import com.klef.ms.sdp.certivexa.dto.UserUpdateRequest;
import com.klef.ms.sdp.certivexa.entity.User;
import com.klef.ms.sdp.certivexa.entity.UserRole;
import com.klef.ms.sdp.certivexa.exception.ResourceNotFoundException;
import com.klef.ms.sdp.certivexa.exception.UnauthorizedException;
import com.klef.ms.sdp.certivexa.repository.UserRepository;
import com.klef.ms.sdp.certivexa.security.JwtUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService, UserDetailsService {
	
	
	private final UserRepository repo;
	
	private final JwtUtil jwtUtil;
	
	private final  PasswordEncoder passwordEncoder;
	
	
	@Override
	public UserResponse registerUser(UserRequest request) {
		
		if(repo.existsByEmail(request.getEmail())) {
			
			throw new RuntimeException("Email Alreaddy Exists");
		}
		
		User user = User.builder()
				.name(request.getName())
				.email(request.getEmail())
				.password(passwordEncoder.encode(request.getPassword()))
				.phoneNumber(request.getPhoneNumber())
				.role(UserRole.USER)
				.build();
		
		User savedUser = repo.save(user);
		
		return mapToResponse(savedUser);
	}

	@Override
	public UserResponse getUserById(Long userId) {
		
		User user = repo.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with ID: " + userId));

        return mapToResponse(user);
		
	}

	@Override
	public List<UserResponse> getAllUsers() {
		
		return repo.findAll()
				.stream()
				.map(this::mapToResponse)
				.toList();
		
	}

	@Override
	public UserResponse updateUser(Long userId, UserUpdateRequest request) {
		
		User user = repo.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found with ID: " + userId));
		
		if (request.getName() != null) {
            user.setName(request.getName());
        }
		
		if (request.getEmail() != null) {

            if (!user.getEmail().equals(request.getEmail())
                    && repo.existsByEmail(request.getEmail())) {

                throw new RuntimeException("Email already registered");
            }

            user.setEmail(request.getEmail());
        }
		
		if (request.getPhoneNumber() != null) {
            user.setPhoneNumber(request.getPhoneNumber());
        }
		
		User updatedUser = repo.save(user);
		
		return mapToResponse(updatedUser);
		
	}

	@Override
	public String deleteUser(Long userId) {
		
		User user = repo.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found with ID: " + userId));
		
		repo.delete(user);
		
		return "User Deleted Successfully.";
		
	}
	
	private UserResponse mapToResponse(User user) {

        return UserResponse.builder()
                .userId(user.getUserId())
                .name(user.getName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

	@Override
	public UserLoginResponse loginUser(UserLoginRequest request) {

	    User user = repo.findByEmail(request.getEmail())
	            .filter(foundUser -> passwordEncoder.matches(
	                    request.getPassword(),
	                    foundUser.getPassword()))
	            .orElseThrow(() ->
	                    new UnauthorizedException(
	                            "Invalid Email or Password"));

	    UserDetails userDetails = loadUserByUsername(user.getEmail());

	    String token = jwtUtil.generateToken(userDetails);

	    return UserLoginResponse.builder()
	            .token(token)
	            .userId(user.getUserId())
	            .name(user.getName())
	            .email(user.getEmail())
	            .role(user.getRole())
	            .phoneNumber(user.getPhoneNumber())
	            .build();
	}	
	@Override
	public UserDetails loadUserByUsername(String username)
	        throws UsernameNotFoundException {

	    User user = repo.findByEmail(username)
	            .orElseThrow(() ->
	                    new UsernameNotFoundException(
	                            "User not found with email: " + username));

	    return org.springframework.security.core.userdetails.User
	            .withUsername(user.getEmail())
	            .password(user.getPassword())
	            .authorities(
	                    new SimpleGrantedAuthority(
	                            "ROLE_" + user.getRole().name()))
	            .build();
	}

	

}
