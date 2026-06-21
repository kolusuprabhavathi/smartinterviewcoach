package com.srgec.smartinterviewcoach.dto;

import lombok.Data;

@Data
public class RegisterRequest {
    private String email;
    private String username;
    private String password;
    private String fullName;
    private String experienceLevel;
    private String targetRole;
}