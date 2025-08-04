package com.fastcleaning.controller;

import com.fastcleaning.model.Reclamation;
import com.fastcleaning.model.Reclamation.StatutReclamation;
import com.fastcleaning.model.Reclamation.TypeReclamation;
import com.fastcleaning.model.Reclamation.PrioriteReclamation;
import com.fastcleaning.service.ReclamationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/reclamations")
public class ReclamationsController {
    
    @Autowired
    private ReclamationService reclamationService;
    
    // Endpoints accessibles à tous les utilisateurs authentifiés
    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT') or hasRole('CLIENT')")
    public ResponseEntity<List<Reclamation>> getAllReclamations() {
        List<Reclamation> reclamations = reclamationService.getAllReclamations();
        return ResponseEntity.ok(reclamations);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT') or hasRole('CLIENT')")
    public ResponseEntity<Reclamation> getReclamationById(@PathVariable Long id) {
        Optional<Reclamation> reclamation = reclamationService.getReclamationById(id);
        return reclamation.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/utilisateur/{utilisateurId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT') or hasRole('CLIENT')")
    public ResponseEntity<List<Reclamation>> getReclamationsByUtilisateur(@PathVariable Long utilisateurId) {
        List<Reclamation> reclamations = reclamationService.getReclamationsByUtilisateur(utilisateurId);
        return ResponseEntity.ok(reclamations);
    }
    
    @GetMapping("/point-collecte/{pointCollecteId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT') or hasRole('CLIENT')")
    public ResponseEntity<List<Reclamation>> getReclamationsByPointCollecte(@PathVariable Long pointCollecteId) {
        List<Reclamation> reclamations = reclamationService.getReclamationsByPointCollecte(pointCollecteId);
        return ResponseEntity.ok(reclamations);
    }
    
    @GetMapping("/type/{type}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<Reclamation>> getReclamationsByType(@PathVariable TypeReclamation type) {
        List<Reclamation> reclamations = reclamationService.getReclamationsByType(type);
        return ResponseEntity.ok(reclamations);
    }
    
    @GetMapping("/statut/{statut}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<Reclamation>> getReclamationsByStatut(@PathVariable StatutReclamation statut) {
        List<Reclamation> reclamations = reclamationService.getReclamationsByStatut(statut);
        return ResponseEntity.ok(reclamations);
    }
    
    @GetMapping("/priorite/{priorite}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<Reclamation>> getReclamationsByPriorite(@PathVariable PrioriteReclamation priorite) {
        List<Reclamation> reclamations = reclamationService.getReclamationsByPriorite(priorite);
        return ResponseEntity.ok(reclamations);
    }
    
    @GetMapping("/urgentes")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<Reclamation>> getReclamationsUrgentes() {
        List<Reclamation> reclamations = reclamationService.getReclamationsUrgentes();
        return ResponseEntity.ok(reclamations);
    }
    
    @GetMapping("/ouvertes")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<Reclamation>> getReclamationsOuvertes() {
        List<Reclamation> reclamations = reclamationService.getReclamationsOuvertes();
        return ResponseEntity.ok(reclamations);
    }
    
    @GetMapping("/recentes")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<Reclamation>> getReclamationsRecentes() {
        List<Reclamation> reclamations = reclamationService.getReclamationsRecentes();
        return ResponseEntity.ok(reclamations);
    }
    
    @GetMapping("/statistiques")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Object> getStatistiquesReclamations() {
        Object statistiques = reclamationService.getStatistiquesReclamations();
        return ResponseEntity.ok(statistiques);
    }
    
    // Endpoints accessibles uniquement aux ADMIN et AGENT
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT') or hasRole('CLIENT')")
    public ResponseEntity<Reclamation> createReclamation(@RequestBody Reclamation reclamation) {
        try {
            // Debug: Log the current authentication
            var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            System.out.println("🔐 Current authentication: " + auth);
            System.out.println("🔐 Authorities: " + auth.getAuthorities());
            System.out.println("🔐 Principal: " + auth.getPrincipal());
            
            Reclamation createdReclamation = reclamationService.createReclamation(reclamation);
            return ResponseEntity.ok(createdReclamation);
        } catch (RuntimeException e) {
            System.out.println("❌ Error creating reclamation: " + e.getMessage());
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Reclamation> updateReclamation(@PathVariable Long id, @RequestBody Reclamation reclamationDetails) {
        try {
            Reclamation updatedReclamation = reclamationService.updateReclamation(id, reclamationDetails);
            return ResponseEntity.ok(updatedReclamation);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PatchMapping("/{id}/assigner-agent")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Reclamation> assignerAgent(
            @PathVariable Long id,
            @RequestBody Map<String, Long> requestBody) {
        try {
            Long agentId = requestBody.get("agentId");
            Reclamation reclamation = reclamationService.assignerAgent(id, agentId);
            return ResponseEntity.ok(reclamation);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    @PatchMapping("/{id}/repondre")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Reclamation> repondreReclamation(
            @PathVariable Long id,
            @RequestBody Map<String, String> requestBody) {
        try {
            String reponse = requestBody.get("reponse");
            Reclamation reclamation = reclamationService.repondreReclamation(id, reponse);
            return ResponseEntity.ok(reclamation);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    @PatchMapping("/{id}/resoudre")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Reclamation> resoudreReclamation(
            @PathVariable Long id,
            @RequestBody Map<String, String> requestBody) {
        try {
            String reponse = requestBody.get("reponse");
            Reclamation reclamation = reclamationService.resoudreReclamation(id, reponse);
            return ResponseEntity.ok(reclamation);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    @PatchMapping("/{id}/fermer")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Reclamation> fermerReclamation(@PathVariable Long id) {
        try {
            Reclamation reclamation = reclamationService.fermerReclamation(id);
            return ResponseEntity.ok(reclamation);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    // Endpoints accessibles uniquement aux ADMIN
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteReclamation(@PathVariable Long id) {
        try {
            reclamationService.deleteReclamation(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
} 