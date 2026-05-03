package com.bootcamp.graduation.userservice.service;

import com.bootcamp.graduation.userservice.dto.AuthResponse;
import com.bootcamp.graduation.userservice.dto.LoginRequest;
import com.bootcamp.graduation.userservice.dto.SignupRequest;
import com.bootcamp.graduation.userservice.dto.UserResponse;
import com.bootcamp.graduation.userservice.entity.Role;
import com.bootcamp.graduation.userservice.entity.User;
import com.bootcamp.graduation.userservice.exception.BusinessException;
import com.bootcamp.graduation.userservice.repository.UserRepository;
import com.bootcamp.graduation.userservice.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Unit Tests")
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .password("encoded-password")
                .firstName("Test")
                .lastName("User")
                .role(Role.USER)
                .build();
    }

    @Test
    @DisplayName("signup creates new user successfully")
    void signup_whenUsernameAndEmailFree_createsUser() {
        SignupRequest req = new SignupRequest();
        req.setUsername("newuser");
        req.setEmail("new@example.com");
        req.setPassword("password123");
        req.setFirstName("New");
        req.setLastName("User");

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded-pw");
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);

        UserResponse result = authService.signup(req);

        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("testuser");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("signup throws when username already taken")
    void signup_whenUsernameExists_throwsBusinessException() {
        SignupRequest req = new SignupRequest();
        req.setUsername("testuser");
        req.setEmail("other@example.com");
        req.setPassword("pass");

        when(userRepository.existsByUsername("testuser")).thenReturn(true);

        assertThatThrownBy(() -> authService.signup(req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Username already taken");
    }

    @Test
    @DisplayName("login returns token for valid credentials")
    void login_whenValidCredentials_returnsAuthResponse() {
        LoginRequest req = new LoginRequest();
        req.setUsername("testuser");
        req.setPassword("password123");

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("password123", "encoded-password")).thenReturn(true);
        when(jwtUtil.generateToken("testuser", "USER")).thenReturn("mock-jwt-token");
        when(jwtUtil.getExpirationMs()).thenReturn(86400000L);

        AuthResponse result = authService.login(req);

        assertThat(result.getToken()).isEqualTo("mock-jwt-token");
        assertThat(result.getUsername()).isEqualTo("testuser");
        assertThat(result.getRole()).isEqualTo("USER");
    }

    @Test
    @DisplayName("login throws when user not found")
    void login_whenUserNotFound_throwsBusinessException() {
        LoginRequest req = new LoginRequest();
        req.setUsername("unknown");
        req.setPassword("pass");

        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Invalid credentials");
    }
}
