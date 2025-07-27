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
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);
        
        Utilisateur utilisateur = utilisateurRepository.findByUsername(loginRequest.getUsername()).orElse(null);
        if (utilisateur != null) {
            utilisateur.setDerniereConnexion(LocalDateTime.now());
            utilisateurRepository.save(utilisateur);
        }
        
        return new AuthResponse(jwt, utilisateur);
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
        utilisateur.setRole(registerRequest.getRole());
        utilisateur.setDateCreation(LocalDateTime.now());
        
        Utilisateur savedUtilisateur = utilisateurRepository.save(utilisateur);
        
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(registerRequest.getUsername(), registerRequest.getPassword()));
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);
        
        return new AuthResponse(jwt, savedUtilisateur);
    }
} 