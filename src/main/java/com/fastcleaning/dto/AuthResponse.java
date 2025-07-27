package com.fastcleaning.dto;

import com.fastcleaning.model.Utilisateur;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    
    private String token;
    private String type = "Bearer";
    private Utilisateur user;
    
    public AuthResponse(String token, Utilisateur user) {
        this.token = token;
        this.user = user;
    }
} 