package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String type = "Bearer";
    private Long companyId;
    private String companyName;
    private String username;
    
    public AuthResponse(String token, Long companyId, String companyName, String username) {
        this.token = token;
        this.companyId = companyId;
        this.companyName = companyName;
        this.username = username;
    }
}

