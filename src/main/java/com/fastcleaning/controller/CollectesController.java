package com.fastcleaning.controller;

import com.fastcleaning.model.Collecte;
import com.fastcleaning.model.Collecte.StatutCollecte;
import com.fastcleaning.service.CollecteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/collectes")
public class CollectesController {
    
    @Autowired
    private CollecteService collecteService;
    
    // Endpoints accessibles à tous les utilisateurs authentifiés
    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT') or hasRole('CLIENT')")
    public ResponseEntity<List<Collecte>> getAllCollectes() {
        List<Collecte> collectes = collecteService.getAllCollectes();
        return ResponseEntity.ok(collectes);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT') or hasRole('CLIENT')")
    public ResponseEntity<Collecte> getCollecteById(@PathVariable Long id) {
        Optional<Collecte> collecte = collecteService.getCollecteById(id);
        return collecte.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/point-collecte/{pointCollecteId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT') or hasRole('CLIENT')")
    public ResponseEntity<List<Collecte>> getCollectesByPointCollecte(@PathVariable Long pointCollecteId) {
        List<Collecte> collectes = collecteService.getCollectesByPointCollecte(pointCollecteId);
        return ResponseEntity.ok(collectes);
    }
    
    @GetMapping("/agent/{agentId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<Collecte>> getCollectesByAgent(@PathVariable Long agentId) {
        List<Collecte> collectes = collecteService.getCollectesByAgent(agentId);
        return ResponseEntity.ok(collectes);
    }
    
    @GetMapping("/client/{clientId}")
    @PreAuthorize("hasRole('CLIENT') or hasRole('ADMIN')")
    public ResponseEntity<List<Collecte>> getCollectesByClient(@PathVariable Long clientId) {
        List<Collecte> collectes = collecteService.getCollectesByClient(clientId);
        return ResponseEntity.ok(collectes);
    }
    
    @GetMapping("/statut/{statut}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<Collecte>> getCollectesByStatut(@PathVariable StatutCollecte statut) {
        List<Collecte> collectes = collecteService.getCollectesByStatut(statut);
        return ResponseEntity.ok(collectes);
    }
    
    @GetMapping("/periode")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<Collecte>> getCollectesByPeriode(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        List<Collecte> collectes = collecteService.getCollectesByPeriode(debut, fin);
        return ResponseEntity.ok(collectes);
    }
    
    @GetMapping("/jour")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<Collecte>> getCollectesDuJour() {
        List<Collecte> collectes = collecteService.getCollectesDuJour();
        return ResponseEntity.ok(collectes);
    }
    
    @GetMapping("/semaine")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<Collecte>> getCollectesDeLaSemaine() {
        List<Collecte> collectes = collecteService.getCollectesDeLaSemaine();
        return ResponseEntity.ok(collectes);
    }
    
    @GetMapping("/mois")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<Collecte>> getCollectesDuMois() {
        List<Collecte> collectes = collecteService.getCollectesDuMois();
        return ResponseEntity.ok(collectes);
    }
    
    @GetMapping("/top")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<Collecte>> getTopCollectes() {
        List<Collecte> collectes = collecteService.getTopCollectes();
        return ResponseEntity.ok(collectes);
    }
    
    @GetMapping("/statistiques")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Object> getStatistiquesCollectes() {
        Object statistiques = collecteService.getStatistiquesCollectes();
        return ResponseEntity.ok(statistiques);
    }
    
    // Endpoint statistiques pour un client
    @GetMapping("/statistiques/client/{clientId}")
    @PreAuthorize("hasRole('CLIENT') or hasRole('ADMIN')")
    public ResponseEntity<Object> getStatistiquesCollectesClient(@PathVariable Long clientId) {
        Object statistiques = collecteService.getStatistiquesCollectesClient(clientId);
        return ResponseEntity.ok(statistiques);
    }
    
    // Endpoints accessibles uniquement aux ADMIN et AGENT
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Collecte> createCollecte(@RequestBody Collecte collecte) {
        try {
            System.out.println("=== DÉBUT CRÉATION COLLECTE (CONTROLLER) ===");
            System.out.println("Données reçues: " + collecte);
            System.out.println("Point de collecte ID: " + (collecte.getPointCollecte() != null ? collecte.getPointCollecte().getId() : "null"));
            System.out.println("Agent ID: " + (collecte.getAgent() != null ? collecte.getAgent().getId() : "null"));
            
            Collecte createdCollecte = collecteService.createCollecte(collecte);
            
            System.out.println("✅ Collecte créée avec succès! ID: " + createdCollecte.getId());
            System.out.println("=== FIN CRÉATION COLLECTE (CONTROLLER) ===");
            
            return ResponseEntity.ok(createdCollecte);
        } catch (RuntimeException e) {
            System.err.println("❌ Erreur lors de la création de la collecte: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(null);
        } catch (Exception e) {
            System.err.println("❌ Erreur inattendue lors de la création de la collecte: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(null);
        }
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Collecte> updateCollecte(@PathVariable Long id, @RequestBody Collecte collecteDetails) {
        try {
            Collecte updatedCollecte = collecteService.updateCollecte(id, collecteDetails);
            return ResponseEntity.ok(updatedCollecte);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PatchMapping("/{id}/demarrer")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Collecte> demarrerCollecte(@PathVariable Long id) {
        try {
            Collecte collecte = collecteService.demarrerCollecte(id);
            return ResponseEntity.ok(collecte);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    @PatchMapping("/{id}/terminer")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Collecte> terminerCollecte(
            @PathVariable Long id,
            @RequestBody Map<String, Object> requestBody) {
        try {
            Double quantiteCollectee = Double.valueOf(requestBody.get("quantiteCollectee").toString());
            String observations = (String) requestBody.get("observations");
            
            Collecte collecte = collecteService.terminerCollecte(id, quantiteCollectee, observations);
            return ResponseEntity.ok(collecte);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    @PatchMapping("/{id}/annuler")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Collecte> annulerCollecte(
            @PathVariable Long id,
            @RequestBody Map<String, String> requestBody) {
        try {
            String raison = requestBody.get("raison");
            Collecte collecte = collecteService.annulerCollecte(id, raison);
            return ResponseEntity.ok(collecte);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    // Endpoints accessibles uniquement aux ADMIN
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCollecte(@PathVariable Long id) {
        try {
            collecteService.deleteCollecte(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // Endpoint pour rechercher des collectes
    @GetMapping("/recherche")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<Collecte>> rechercherCollectes(
            @RequestParam(required = false) Long pointCollecteId,
            @RequestParam(required = false) Long agentId,
            @RequestParam(required = false) StatutCollecte statut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFin) {
        
        List<Collecte> collectes = collecteService.getAllCollectes();
        
        // Filtrer par point de collecte
        if (pointCollecteId != null) {
            collectes = collectes.stream()
                    .filter(c -> c.getPointCollecte() != null && c.getPointCollecte().getId().equals(pointCollecteId))
                    .toList();
        }
        
        // Filtrer par agent
        if (agentId != null) {
            collectes = collectes.stream()
                    .filter(c -> c.getAgent() != null && c.getAgent().getId().equals(agentId))
                    .toList();
        }
        
        // Filtrer par statut
        if (statut != null) {
            collectes = collectes.stream()
                    .filter(c -> c.getStatut() == statut)
                    .toList();
        }
        
        // Filtrer par période
        if (dateDebut != null && dateFin != null) {
            collectes = collectes.stream()
                    .filter(c -> c.getDateCollecte() != null && 
                            c.getDateCollecte().isAfter(dateDebut) && 
                            c.getDateCollecte().isBefore(dateFin))
                    .toList();
        }
        
        return ResponseEntity.ok(collectes);
    }
} 