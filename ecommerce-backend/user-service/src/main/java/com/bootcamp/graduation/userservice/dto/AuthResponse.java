package com.bootcamp.graduation.userservice.dto;

import lombok.Data;

@Data
public class AuthResponse {
    private String token;
    private String tokenType = "Bearer";
    private Long expiresIn;
    private String username;
    private String role;
}
