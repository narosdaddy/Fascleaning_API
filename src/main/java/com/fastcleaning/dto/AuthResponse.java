package com.fastcleaning.dto;

import com.fastcleaning.model.Utilisateur;

public class AuthResponse {
    
    private String token;
    private String type = "Bearer";
    private Utilisateur utilisateur;
    
    // Constructeurs
    public AuthResponse() {}
    
    public AuthResponse(String token, Utilisateur utilisateur) {
        this.token = token;
        this.utilisateur = utilisateur;
    }
    
    public AuthResponse(String token, String type, Utilisateur utilisateur) {
        this.token = token;
        this.type = type;
        this.utilisateur = utilisateur;
    }
    
    // Getters et Setters
    public String getToken() {
        return token;
    }
    
    public void setToken(String token) {
        this.token = token;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public Utilisateur getUtilisateur() {
        return utilisateur;
    }
    
    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }
} 