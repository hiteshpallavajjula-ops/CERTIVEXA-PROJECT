package com.klef.ms.sdp.certivexa.controller;



import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klef.ms.sdp.certivexa.dto.UserLoginRequest;
import com.klef.ms.sdp.certivexa.dto.UserLoginResponse;
import com.klef.ms.sdp.certivexa.dto.UserRequest;
import com.klef.ms.sdp.certivexa.dto.UserResponse;
import com.klef.ms.sdp.certivexa.dto.UserUpdateRequest;
import com.klef.ms.sdp.certivexa.exception.UnauthorizedException;
import com.klef.ms.sdp.certivexa.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/certivexa/users")
@RequiredArgsConstructor
public class UserController {
	
	private final UserService service;
	
	@GetMapping("/")
	public String home() {
		
		return "Welcoe to User Service Project.";
	}
	
	@GetMapping("/test")
	public String test() {
		
		return "This is the userService public test module";
	}
	
	// Register a new user
    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerUser(
            @RequestBody UserRequest request) {

        UserResponse response = service.registerUser(request);

        return new ResponseEntity<>(response,HttpStatus.CREATED);
    }
    
 // Get user by ID
    @GetMapping("/display/{userId}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable Long userId,
            @AuthenticationPrincipal UserDetails loggedInUser) {

        UserResponse user = service.getUserById(userId);

        boolean isAdmin = loggedInUser.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

        boolean isOwner = user.getEmail().equalsIgnoreCase(
                loggedInUser.getUsername());

        if (!isAdmin && !isOwner) {
            throw new UnauthorizedException(
                    "You are not authorized to view this user's profile");
        }

        return ResponseEntity.ok(user);
    }
    
    
    // Get all users
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/displayall")
    public ResponseEntity<List<UserResponse>> getAllUsers() {

        return ResponseEntity.ok(service.getAllUsers());
    }
    
 // Update user profile
    @PutMapping("/update/{userId}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long userId,
            @RequestBody UserUpdateRequest request,
            @AuthenticationPrincipal UserDetails loggedInUser) {

        UserResponse existingUser = service.getUserById(userId);

        if (!existingUser.getEmail().equalsIgnoreCase(
                loggedInUser.getUsername())) {

            throw new UnauthorizedException(
                    "You can only update your own profile");
        }

        return ResponseEntity.ok(service.updateUser(userId, request));
    }
    
 // Delete user
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete/{userId}")
    public ResponseEntity<String> deleteUser(
            @PathVariable Long userId) {

        return ResponseEntity.ok(service.deleteUser(userId));
    }
    
 // User Login - Generate JWT
    @PostMapping("/login")
    public ResponseEntity<UserLoginResponse> loginUser(
            @RequestBody UserLoginRequest request) {

        UserLoginResponse response = service.loginUser(request);

        return ResponseEntity.ok(response);
    }
    
 

	
	
    
    
    
}
