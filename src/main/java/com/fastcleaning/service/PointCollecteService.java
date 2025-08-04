package com.fastcleaning.service;

import com.fastcleaning.model.PointCollecte;
import com.fastcleaning.model.PointCollecte.TypeDechet;
import com.fastcleaning.repository.PointCollecteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
    
    public List<PointCollecte> getPointsCollecteByIds(List<Long> ids) {
        return pointCollecteRepository.findAllById(ids);
    }
    
    public Object getStatistiquesPointsCollecte() {
        List<PointCollecte> allPoints = getAllPointsCollecte();
        
        // Calculer les statistiques
        long totalPoints = allPoints.size();
        long pointsActifs = allPoints.stream().filter(PointCollecte::isActif).count();
        long pointsPleins = allPoints.stream().filter(p -> p.getNiveauRemplissage() >= 80).count();
        
        double niveauMoyen = allPoints.stream()
                .mapToInt(p -> p.getNiveauRemplissage() != null ? p.getNiveauRemplissage() : 0)
                .average()
                .orElse(0.0);
        
        // Top 5 des points de collecte par nombre de collectes (simulation)
        List<Map<String, Object>> topPoints = allPoints.stream()
                .limit(5)
                .map(point -> {
                    Map<String, Object> pointData = new HashMap<>();
                    pointData.put("id", point.getId());
                    pointData.put("nom", point.getNom());
                    pointData.put("adresse", point.getAdresse());
                    pointData.put("nombreCollectes", (int) (Math.random() * 50) + 10); // Simulation
                    pointData.put("quantiteTotale", (int) (Math.random() * 1000) + 100); // Simulation
                    pointData.put("frequence", (int) (Math.random() * 10) + 2); // Simulation
                    return pointData;
                })
                .toList();
        
        Map<String, Object> result = new HashMap<>();
        result.put("totalPoints", totalPoints);
        result.put("pointsActifs", pointsActifs);
        result.put("pointsPleins", pointsPleins);
        result.put("niveauMoyen", Math.round(niveauMoyen));
        result.put("topPoints", topPoints);
        return result;
    }
} 