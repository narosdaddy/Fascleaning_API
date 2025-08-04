package com.fastcleaning.controller;

import com.fastcleaning.dto.AuthResponse;
import com.fastcleaning.dto.LoginRequest;
import com.fastcleaning.dto.RegisterRequest;
import com.fastcleaning.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            System.out.println("🔐 Contrôleur: Tentative d'authentification pour " + loginRequest.getUsername());
            AuthResponse response = authService.authenticateUser(loginRequest);
            System.out.println("🔐 Contrôleur: Authentification réussie pour " + loginRequest.getUsername());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("🔐 Contrôleur: Erreur d'authentification: " + e.getMessage());
            e.printStackTrace();
            // Renvoie toujours un objet JSON avec un champ 'message' (String)
            return ResponseEntity.status(403).body(Map.of("message", "Email ou mot de passe incorrect: " + e.getMessage()));
        }
    }
    
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterRequest registerRequest) {
        try {
            AuthResponse response = authService.registerUser(registerRequest);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur d'inscription: " + e.getMessage());
        }
    }
    
    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("API d'authentification fonctionnelle");
    }
} 