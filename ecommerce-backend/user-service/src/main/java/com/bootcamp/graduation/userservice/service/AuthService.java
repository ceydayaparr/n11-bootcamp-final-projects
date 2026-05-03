package com.bootcamp.graduation.userservice.service;

import com.bootcamp.graduation.userservice.dto.*;
import com.bootcamp.graduation.userservice.entity.Role;
import com.bootcamp.graduation.userservice.entity.User;
import com.bootcamp.graduation.userservice.exception.BusinessException;
import com.bootcamp.graduation.userservice.repository.UserRepository;
import com.bootcamp.graduation.userservice.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UserResponse signup(SignupRequest req) {
        if (userRepository.existsByUsername(req.getUsername())) {
            throw new BusinessException("Username already taken", HttpStatus.CONFLICT);
        }
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new BusinessException("Email already registered", HttpStatus.CONFLICT);
        }
        User user = User.builder()
                .username(req.getUsername())
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .role(Role.USER)
                .build();
        User saved = userRepository.save(user);
        return toResponse(saved);
    }

    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByUsername(req.getUsername())
                .orElseThrow(() -> new BusinessException("Invalid credentials", HttpStatus.UNAUTHORIZED));
        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new BusinessException("Invalid credentials", HttpStatus.UNAUTHORIZED);
        }
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());
        AuthResponse res = new AuthResponse();
        res.setToken(token);
        res.setTokenType("Bearer");
        res.setExpiresIn(jwtUtil.getExpirationMs() / 1000);
        res.setUsername(user.getUsername());
        res.setRole(user.getRole().name());
        return res;
    }

    private UserResponse toResponse(User u) {
        UserResponse r = new UserResponse();
        r.setId(u.getId());
        r.setUsername(u.getUsername());
        r.setEmail(u.getEmail());
        r.setFirstName(u.getFirstName());
        r.setLastName(u.getLastName());
        r.setRole(u.getRole().name());
        return r;
    }
}
