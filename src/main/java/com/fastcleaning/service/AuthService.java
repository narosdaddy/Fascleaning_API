package com.fastcleaning.service;

import com.fastcleaning.dto.AuthResponse;
import com.fastcleaning.dto.LoginRequest;
import com.fastcleaning.dto.RegisterRequest;
import com.fastcleaning.model.Role;
import com.fastcleaning.model.Utilisateur;
import com.fastcleaning.repository.UtilisateurRepository;
import com.fastcleaning.config.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuthService {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private UtilisateurRepository utilisateurRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    public AuthResponse authenticateUser(LoginRequest loginRequest) {
        try {
            System.out.println("🔐 Tentative d'authentification pour l'utilisateur: " + loginRequest.getUsername());
            
            // Vérifier si l'utilisateur existe
            Utilisateur utilisateur = utilisateurRepository.findByUsername(loginRequest.getUsername()).orElse(null);
            if (utilisateur == null) {
                System.out.println("❌ Utilisateur non trouvé: " + loginRequest.getUsername());
                throw new RuntimeException("Utilisateur non trouvé");
            }
            
            System.out.println("✅ Utilisateur trouvé: " + utilisateur.getUsername() + " (Role: " + utilisateur.getRole() + ")");
            
            // Vérifier le mot de passe manuellement
            if (!passwordEncoder.matches(loginRequest.getPassword(), utilisateur.getPassword())) {
                System.out.println("❌ Mot de passe incorrect pour: " + loginRequest.getUsername());
                throw new RuntimeException("Mot de passe incorrect");
            }
            
            System.out.println("✅ Mot de passe correct pour: " + loginRequest.getUsername());
            
            // Créer l'authentification manuellement
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                utilisateur, null, utilisateur.getAuthorities());
            
            System.out.println("✅ Authentification créée manuellement pour: " + loginRequest.getUsername());
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = jwtUtils.generateJwtToken(authentication);
            
            if (utilisateur != null) {
                utilisateur.setDerniereConnexion(LocalDateTime.now());
                utilisateurRepository.save(utilisateur);
            }
            
            return new AuthResponse(jwt, utilisateur);
        } catch (Exception e) {
            System.out.println("❌ Erreur d'authentification: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
    
    public AuthResponse registerUser(RegisterRequest registerRequest) {
        if (utilisateurRepository.existsByUsername(registerRequest.getUsername())) {
            throw new RuntimeException("Erreur: Le nom d'utilisateur est déjà pris!");
        }
        
        if (utilisateurRepository.existsByEmail(registerRequest.getEmail())) {
            throw new RuntimeException("Erreur: L'email est déjà utilisé!");
        }
        
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setUsername(registerRequest.getUsername());
        utilisateur.setEmail(registerRequest.getEmail());
        utilisateur.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        utilisateur.setNom(registerRequest.getNom());
        utilisateur.setPrenom(registerRequest.getPrenom());
        utilisateur.setTelephone(registerRequest.getTelephone());
        utilisateur.setAdresse(registerRequest.getAdresse());
        utilisateur.setRole(Role.valueOf(registerRequest.getRole()));
        utilisateur.setDateCreation(LocalDateTime.now());
        
        Utilisateur savedUtilisateur = utilisateurRepository.save(utilisateur);
        
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(registerRequest.getUsername(), registerRequest.getPassword()));
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);
        
        return new AuthResponse(jwt, savedUtilisateur);
    }
} 