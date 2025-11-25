package com.healthcare.dto;

import com.healthcare.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String type = "Bearer";
    private String email;
    private User.Role role;
    private Long userId;
    
    public AuthResponse(String token, String email, User.Role role, Long userId) {
        this.token = token;
        this.email = email;
        this.role = role;
        this.userId = userId;
    }
}
