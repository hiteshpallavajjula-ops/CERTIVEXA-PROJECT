package com.klef.ms.sdp.certivexa.test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.klef.ms.sdp.certivexa.entity.User;
import com.klef.ms.sdp.certivexa.entity.UserRole;
import com.klef.ms.sdp.certivexa.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootTest
@AutoConfigureMockMvc
class UserServiceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String adminEmail;

    @BeforeEach
    void setUp() {
        adminEmail = "integration-admin-" + UUID.randomUUID() + "@example.com";
        userRepository.saveAndFlush(User.builder()
                .name("Integration Admin")
                .email(adminEmail)
                .password(passwordEncoder.encode("admin"))
                .phoneNumber("9876543210")
                .role(UserRole.ADMIN)
                .build());
    }
    
    @AfterEach
    void cleanup() {
        userRepository.findByEmail(adminEmail)
                .ifPresent(userRepository::delete);
    }

    private String getJwtToken() throws Exception {
        String loginRequest = String.format(
                "{\"email\":\"%s\",\"password\":\"admin\"}", adminEmail);

        MvcResult result = mockMvc.perform(post("/certivexa/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginRequest))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode tokenNode = objectMapper
                .readTree(result.getResponse().getContentAsString())
                .get("token");

        assertNotNull(tokenNode, "JWT token was not generated");
        assertFalse(tokenNode.asText().isBlank(), "JWT token is empty");
        return tokenNode.asText();
    }

    @Test
    void testValidWorkflow() throws Exception {
        String token = getJwtToken();

        MvcResult result = mockMvc.perform(get("/certivexa/users/displayall")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        assertNotNull(response);
        assertFalse(response.isBlank());
        assertTrue(response.startsWith("["));
    }

    @Test
    void testInvalidJwt() throws Exception {
        mockMvc.perform(get("/certivexa/users/displayall")
                        .header("Authorization", "Bearer invalid-jwt-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testNoJwtToken() throws Exception {
        mockMvc.perform(get("/certivexa/users/displayall"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testPublicTestApi() throws Exception {
        mockMvc.perform(get("/certivexa/users/test"))
                .andExpect(status().isOk())
                .andExpect(content().string("This is the userService public test module"));
    }
}
