package com.fastcleaning.controller;

import com.fastcleaning.model.Role;
import com.fastcleaning.model.Utilisateur;
import com.fastcleaning.service.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/utilisateurs")
public class UtilisateurController {
    
    @Autowired
    private UtilisateurService utilisateurService;
    
    // Endpoints accessibles uniquement aux ADMIN
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Utilisateur>> getAllUtilisateurs() {
        List<Utilisateur> utilisateurs = utilisateurService.getAllUtilisateurs();
        return ResponseEntity.ok(utilisateurs);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal.id")
    public ResponseEntity<Utilisateur> getUtilisateurById(@PathVariable Long id) {
        Optional<Utilisateur> utilisateur = utilisateurService.getUtilisateurById(id);
        return utilisateur.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/role/{role}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Utilisateur>> getUtilisateursByRole(@PathVariable Role role) {
        List<Utilisateur> utilisateurs = utilisateurService.getUtilisateursByRole(role);
        return ResponseEntity.ok(utilisateurs);
    }
    
    @GetMapping("/active")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Utilisateur>> getActiveUtilisateurs() {
        List<Utilisateur> utilisateurs = utilisateurService.getActiveUtilisateurs();
        return ResponseEntity.ok(utilisateurs);
    }
    
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Utilisateur>> searchUtilisateurs(@RequestParam String keyword) {
        List<Utilisateur> utilisateurs = utilisateurService.searchUtilisateurs(keyword);
        return ResponseEntity.ok(utilisateurs);
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createUtilisateur(@RequestBody Utilisateur utilisateur) {
        try {
            // Validation des champs requis
            if (utilisateur.getUsername() == null || utilisateur.getUsername().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Le nom d'utilisateur est requis");
            }
            if (utilisateur.getPassword() == null || utilisateur.getPassword().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Le mot de passe est requis");
            }
            if (utilisateur.getNom() == null || utilisateur.getNom().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Le nom est requis");
            }
            if (utilisateur.getPrenom() == null || utilisateur.getPrenom().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Le prénom est requis");
            }
            if (utilisateur.getEmail() == null || utilisateur.getEmail().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("L'email est requis");
            }
            if (utilisateur.getRole() == null) {
                return ResponseEntity.badRequest().body("Le rôle est requis");
            }
            
            Utilisateur createdUtilisateur = utilisateurService.createUtilisateur(utilisateur);
            return ResponseEntity.ok(createdUtilisateur);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal.id")
    public ResponseEntity<Utilisateur> updateUtilisateur(@PathVariable Long id, @RequestBody Utilisateur utilisateurDetails) {
        try {
            Utilisateur updatedUtilisateur = utilisateurService.updateUtilisateur(id, utilisateurDetails);
            return ResponseEntity.ok(updatedUtilisateur);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUtilisateur(@PathVariable Long id) {
        try {
            utilisateurService.deleteUtilisateur(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> activateUtilisateur(@PathVariable Long id) {
        try {
            utilisateurService.activateUtilisateur(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // Endpoint pour obtenir les agents (accessibles aux ADMIN et AGENT)
    @GetMapping("/agents")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<Utilisateur>> getAgents() {
        List<Utilisateur> agents = utilisateurService.getUtilisateursByRole(Role.AGENT);
        return ResponseEntity.ok(agents);
    }
    
    // Endpoint pour obtenir les clients (accessibles aux ADMIN et AGENT)
    @GetMapping("/clients")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<Utilisateur>> getClients() {
        List<Utilisateur> clients = utilisateurService.getUtilisateursByRole(Role.CLIENT);
        return ResponseEntity.ok(clients);
    }
} 