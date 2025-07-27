package com.fastcleaning.service;

import com.fastcleaning.model.PointCollecte;
import com.fastcleaning.model.PointCollecte.TypeDechet;
import com.fastcleaning.repository.PointCollecteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PointCollecteService {
    
    @Autowired
    private PointCollecteRepository pointCollecteRepository;
    
    public List<PointCollecte> getAllPointsCollecte() {
        return pointCollecteRepository.findAll();
    }
    
    public Optional<PointCollecte> getPointCollecteById(Long id) {
        return pointCollecteRepository.findById(id);
    }
    
    public List<PointCollecte> getPointsCollecteByType(TypeDechet typeDechet) {
        return pointCollecteRepository.findByTypeDechet(typeDechet);
    }
    
    public List<PointCollecte> getActivePointsCollecte() {
        return pointCollecteRepository.findByActif(true);
    }
    
    public List<PointCollecte> getPointsCollecteByNiveauRemplissage(Integer seuil) {
        return pointCollecteRepository.findByNiveauRemplissageSuperieur(seuil);
    }
    
    public List<PointCollecte> getPointsCollecteByProximite(Double latitude, Double longitude, Double rayon) {
        return pointCollecteRepository.findByProximite(latitude, longitude, rayon);
    }
    
    public List<PointCollecte> searchPointsCollecte(String keyword) {
        return pointCollecteRepository.findByKeyword(keyword);
    }
    
    public PointCollecte createPointCollecte(PointCollecte pointCollecte) {
        pointCollecte.setDateCreation(LocalDateTime.now());
        pointCollecte.setActif(true);
        return pointCollecteRepository.save(pointCollecte);
    }
    
    public PointCollecte updatePointCollecte(Long id, PointCollecte pointCollecteDetails) {
        PointCollecte pointCollecte = pointCollecteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Point de collecte non trouvé"));
        
        pointCollecte.setNom(pointCollecteDetails.getNom());
        pointCollecte.setAdresse(pointCollecteDetails.getAdresse());
        pointCollecte.setLatitude(pointCollecteDetails.getLatitude());
        pointCollecte.setLongitude(pointCollecteDetails.getLongitude());
        pointCollecte.setDescription(pointCollecteDetails.getDescription());
        pointCollecte.setTypeDechet(pointCollecteDetails.getTypeDechet());
        pointCollecte.setCapaciteMax(pointCollecteDetails.getCapaciteMax());
        pointCollecte.setNiveauRemplissage(pointCollecteDetails.getNiveauRemplissage());
        
        return pointCollecteRepository.save(pointCollecte);
    }
    
    public void deletePointCollecte(Long id) {
        PointCollecte pointCollecte = pointCollecteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Point de collecte non trouvé"));
        
        pointCollecte.setActif(false);
        pointCollecteRepository.save(pointCollecte);
    }
    
    public void updateNiveauRemplissage(Long id, Integer nouveauNiveau) {
        PointCollecte pointCollecte = pointCollecteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Point de collecte non trouvé"));
        
        pointCollecte.setNiveauRemplissage(nouveauNiveau);
        pointCollecteRepository.save(pointCollecte);
    }
    
    public void updateDerniereCollecte(Long id) {
        PointCollecte pointCollecte = pointCollecteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Point de collecte non trouvé"));
        
        pointCollecte.setDerniereCollecte(LocalDateTime.now());
        pointCollecteRepository.save(pointCollecte);
    }
    
    public List<PointCollecte> getPointsCollecteNecessitantCollecte() {
        LocalDateTime seuil = LocalDateTime.now().minusDays(7); // Collecte nécessaire si plus de 7 jours
        return pointCollecteRepository.findByDerniereCollecteAnterieure(seuil);
    }
} 