package com.klef.ms.sdp.certivexa.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import com.klef.ms.sdp.certivexa.entity.User;
import com.klef.ms.sdp.certivexa.entity.UserRole;
import com.klef.ms.sdp.certivexa.repository.UserRepository;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserRepositoryTest {

    @Autowired
    private UserRepository repository;

    private User user;

    @BeforeEach
    void setUp() {
        user = repository.save(User.builder()
                .name("Repository Test User")
                .email("repository-test@example.com")
                .password("encoded-password")
                .phoneNumber("9876543210")
                .role(UserRole.USER)
                .build());
    }

    @Test
    void testFindAllUsers() {
        List<User> users = repository.findAll();

        assertNotNull(users);
        assertFalse(users.isEmpty());
    }

    @Test
    void testFindUserById() {
        Optional<User> foundUser = repository.findById(user.getUserId());

        assertTrue(foundUser.isPresent());
        assertEquals(user.getUserId(), foundUser.get().getUserId());
    }

    @Test
    void testFindUserByEmail() {
        Optional<User> foundUser = repository.findByEmail(user.getEmail());

        assertTrue(foundUser.isPresent());
        assertEquals(user.getEmail(), foundUser.get().getEmail());
        assertEquals(UserRole.USER, foundUser.get().getRole());
    }

    @Test
    void testFindUserByInvalidEmail() {
        Optional<User> user = repository.findByEmail("notfound@gmail.com");

        assertTrue(user.isEmpty());
    }

    @Test
    void testDatabaseConnection() {
        assertTrue(repository.count() >= 0);
    }

    @Test
    void testUserDetails() {
        User foundUser = repository.findById(user.getUserId()).orElseThrow();

        assertNotNull(foundUser.getName());
        assertNotNull(foundUser.getEmail());
        assertNotNull(foundUser.getPassword());
        assertNotNull(foundUser.getRole());
    }

    @Test
    void testUserRole() {
        User foundUser = repository.findById(user.getUserId()).orElseThrow();

        assertEquals(UserRole.USER, foundUser.getRole());
    }

    @Test
    void testUserRoles() {
        List<User> users = repository.findAll()
                .stream()
                .filter(user -> user.getRole() == UserRole.USER)
                .toList();

        assertFalse(users.isEmpty());
    }
}
