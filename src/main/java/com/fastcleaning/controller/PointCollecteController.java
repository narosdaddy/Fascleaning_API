package com.fastcleaning.controller;

import com.fastcleaning.model.PointCollecte;
import com.fastcleaning.model.PointCollecte.TypeDechet;
import com.fastcleaning.service.PointCollecteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/points-collecte")
public class PointCollecteController {
    
    @Autowired
    private PointCollecteService pointCollecteService;
    
    // Endpoints accessibles à tous les utilisateurs authentifiés
    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT') or hasRole('CLIENT')")
    public ResponseEntity<List<PointCollecte>> getAllPointsCollecte() {
        List<PointCollecte> pointsCollecte = pointCollecteService.getAllPointsCollecte();
        return ResponseEntity.ok(pointsCollecte);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT') or hasRole('CLIENT')")
    public ResponseEntity<PointCollecte> getPointCollecteById(@PathVariable Long id) {
        Optional<PointCollecte> pointCollecte = pointCollecteService.getPointCollecteById(id);
        return pointCollecte.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/type/{typeDechet}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT') or hasRole('CLIENT')")
    public ResponseEntity<List<PointCollecte>> getPointsCollecteByType(@PathVariable TypeDechet typeDechet) {
        List<PointCollecte> pointsCollecte = pointCollecteService.getPointsCollecteByType(typeDechet);
        return ResponseEntity.ok(pointsCollecte);
    }
    
    @GetMapping("/active")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT') or hasRole('CLIENT')")
    public ResponseEntity<List<PointCollecte>> getActivePointsCollecte() {
        List<PointCollecte> pointsCollecte = pointCollecteService.getActivePointsCollecte();
        return ResponseEntity.ok(pointsCollecte);
    }
    
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT') or hasRole('CLIENT')")
    public ResponseEntity<List<PointCollecte>> searchPointsCollecte(@RequestParam String keyword) {
        List<PointCollecte> pointsCollecte = pointCollecteService.searchPointsCollecte(keyword);
        return ResponseEntity.ok(pointsCollecte);
    }
    
    @GetMapping("/proximite")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT') or hasRole('CLIENT')")
    public ResponseEntity<List<PointCollecte>> getPointsCollecteByProximite(
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam Double rayon) {
        List<PointCollecte> pointsCollecte = pointCollecteService.getPointsCollecteByProximite(latitude, longitude, rayon);
        return ResponseEntity.ok(pointsCollecte);
    }
    
    // Endpoints accessibles uniquement aux ADMIN et AGENT
    @GetMapping("/niveau-remplissage")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<PointCollecte>> getPointsCollecteByNiveauRemplissage(@RequestParam Integer seuil) {
        List<PointCollecte> pointsCollecte = pointCollecteService.getPointsCollecteByNiveauRemplissage(seuil);
        return ResponseEntity.ok(pointsCollecte);
    }
    
    @GetMapping("/necessitant-collecte")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<PointCollecte>> getPointsCollecteNecessitantCollecte() {
        List<PointCollecte> pointsCollecte = pointCollecteService.getPointsCollecteNecessitantCollecte();
        return ResponseEntity.ok(pointsCollecte);
    }
    
    @GetMapping("/statistiques")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Object> getStatistiquesPointsCollecte() {
        Object statistiques = pointCollecteService.getStatistiquesPointsCollecte();
        return ResponseEntity.ok(statistiques);
    }
    
    // Endpoints accessibles uniquement aux ADMIN
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PointCollecte> createPointCollecte(@RequestBody PointCollecte pointCollecte) {
        PointCollecte createdPointCollecte = pointCollecteService.createPointCollecte(pointCollecte);
        return ResponseEntity.ok(createdPointCollecte);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PointCollecte> updatePointCollecte(@PathVariable Long id, @RequestBody PointCollecte pointCollecteDetails) {
        try {
            PointCollecte updatedPointCollecte = pointCollecteService.updatePointCollecte(id, pointCollecteDetails);
            return ResponseEntity.ok(updatedPointCollecte);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deletePointCollecte(@PathVariable Long id) {
        try {
            pointCollecteService.deletePointCollecte(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // Endpoints accessibles aux ADMIN et AGENT
    @PatchMapping("/{id}/niveau-remplissage")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Void> updateNiveauRemplissage(@PathVariable Long id, @RequestParam Integer nouveauNiveau) {
        try {
            pointCollecteService.updateNiveauRemplissage(id, nouveauNiveau);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PatchMapping("/{id}/derniere-collecte")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Void> updateDerniereCollecte(@PathVariable Long id) {
        try {
            pointCollecteService.updateDerniereCollecte(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
} 