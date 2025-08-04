package com.fastcleaning.controller;

import com.fastcleaning.model.Tournee;
import com.fastcleaning.model.Tournee.StatutTournee;
import com.fastcleaning.service.TourneeService;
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
@RequestMapping("/tournees")
public class TourneesController {
    
    @Autowired
    private TourneeService tourneeService;
    
    // Endpoints accessibles à tous les utilisateurs authentifiés
    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT') or hasRole('CLIENT')")
    public ResponseEntity<List<Tournee>> getAllTournees() {
        List<Tournee> tournees = tourneeService.getAllTournees();
        return ResponseEntity.ok(tournees);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT') or hasRole('CLIENT')")
    public ResponseEntity<Tournee> getTourneeById(@PathVariable Long id) {
        Optional<Tournee> tournee = tourneeService.getTourneeById(id);
        return tournee.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/agent/{agentId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<Tournee>> getTourneesByAgent(@PathVariable Long agentId) {
        List<Tournee> tournees = tourneeService.getTourneesByAgent(agentId);
        return ResponseEntity.ok(tournees);
    }
    
    @GetMapping("/statut/{statut}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<Tournee>> getTourneesByStatut(@PathVariable StatutTournee statut) {
        List<Tournee> tournees = tourneeService.getTourneesByStatut(statut);
        return ResponseEntity.ok(tournees);
    }
    
    @GetMapping("/periode")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<Tournee>> getTourneesByPeriode(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        List<Tournee> tournees = tourneeService.getTourneesByPeriode(debut, fin);
        return ResponseEntity.ok(tournees);
    }
    
    @GetMapping("/jour")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<Tournee>> getTourneesDuJour() {
        List<Tournee> tournees = tourneeService.getTourneesDuJour();
        return ResponseEntity.ok(tournees);
    }
    
    @GetMapping("/semaine")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<Tournee>> getTourneesDeLaSemaine() {
        List<Tournee> tournees = tourneeService.getTourneesDeLaSemaine();
        return ResponseEntity.ok(tournees);
    }
    
    @GetMapping("/futures")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<Tournee>> getTourneesFutures() {
        List<Tournee> tournees = tourneeService.getTourneesFutures();
        return ResponseEntity.ok(tournees);
    }
    
    @GetMapping("/recherche")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<Tournee>> searchTournees(@RequestParam String keyword) {
        List<Tournee> tournees = tourneeService.searchTournees(keyword);
        return ResponseEntity.ok(tournees);
    }
    
    @GetMapping("/statistiques")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Object> getStatistiquesTournees() {
        Object statistiques = tourneeService.getStatistiquesTournees();
        return ResponseEntity.ok(statistiques);
    }
    
    // Endpoints accessibles uniquement aux ADMIN et AGENT
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Tournee> createTournee(@RequestBody Tournee tournee) {
        try {
            Tournee createdTournee = tourneeService.createTournee(tournee);
            return ResponseEntity.ok(createdTournee);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Tournee> updateTournee(@PathVariable Long id, @RequestBody Tournee tourneeDetails) {
        try {
            Tournee updatedTournee = tourneeService.updateTournee(id, tourneeDetails);
            return ResponseEntity.ok(updatedTournee);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PatchMapping("/{id}/demarrer")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Tournee> demarrerTournee(@PathVariable Long id) {
        try {
            Tournee tournee = tourneeService.demarrerTournee(id);
            return ResponseEntity.ok(tournee);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    @PatchMapping("/{id}/terminer")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Tournee> terminerTournee(@PathVariable Long id) {
        try {
            Tournee tournee = tourneeService.terminerTournee(id);
            return ResponseEntity.ok(tournee);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    @PatchMapping("/{id}/annuler")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Tournee> annulerTournee(
            @PathVariable Long id,
            @RequestBody Map<String, String> requestBody) {
        try {
            String raison = requestBody.get("raison");
            Tournee tournee = tourneeService.annulerTournee(id, raison);
            return ResponseEntity.ok(tournee);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    @PatchMapping("/{id}/assigner-agent")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Tournee> assignerAgent(
            @PathVariable Long id,
            @RequestBody Map<String, Long> requestBody) {
        try {
            Long agentId = requestBody.get("agentId");
            Tournee tournee = tourneeService.assignerAgent(id, agentId);
            return ResponseEntity.ok(tournee);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    // Endpoints accessibles uniquement aux ADMIN
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteTournee(@PathVariable Long id) {
        try {
            tourneeService.deleteTournee(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
} 