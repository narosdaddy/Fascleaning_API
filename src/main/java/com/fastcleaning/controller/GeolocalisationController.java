package com.fastcleaning.controller;

import com.fastcleaning.model.PointCollecte;
import com.fastcleaning.service.GeolocalisationService;
import com.fastcleaning.service.PointCollecteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/geolocalisation")
@CrossOrigin(origins = "*")
public class GeolocalisationController {

    @Autowired
    private GeolocalisationService geolocalisationService;

    @Autowired
    private PointCollecteService pointCollecteService;

    /**
     * Obtenir les statistiques géographiques de tous les points de collecte
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStatistiquesGeographiques() {
        List<PointCollecte> points = pointCollecteService.getAllPointsCollecte();
        Map<String, Object> stats = geolocalisationService.calculerStatistiquesGeographiques(points);
        return ResponseEntity.ok(stats);
    }

    /**
     * Trouver les points de collecte dans un rayon donné
     */
    @GetMapping("/points-dans-rayon")
    public ResponseEntity<List<PointCollecte>> getPointsDansRayon(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(defaultValue = "10.0") double rayonKm) {
        
        List<PointCollecte> tousLesPoints = pointCollecteService.getAllPointsCollecte();
        List<PointCollecte> pointsDansRayon = geolocalisationService.trouverPointsDansRayon(
            tousLesPoints, lat, lon, rayonKm);
        
        return ResponseEntity.ok(pointsDansRayon);
    }

    /**
     * Trouver le point de collecte le plus proche
     */
    @GetMapping("/point-le-plus-proche")
    public ResponseEntity<PointCollecte> getPointLePlusProche(
            @RequestParam double lat,
            @RequestParam double lon) {
        
        List<PointCollecte> points = pointCollecteService.getAllPointsCollecte();
        PointCollecte pointLePlusProche = geolocalisationService.trouverPointLePlusProche(points, lat, lon);
        
        return ResponseEntity.ok(pointLePlusProche);
    }

    /**
     * Optimiser un itinéraire entre plusieurs points
     */
    @PostMapping("/optimiser-itineraire")
    public ResponseEntity<Map<String, Object>> optimiserItineraire(
            @RequestParam double latDepart,
            @RequestParam double lonDepart,
            @RequestBody List<Long> pointIds) {
        
        List<PointCollecte> points = pointCollecteService.getPointsCollecteByIds(pointIds);
        List<PointCollecte> itineraireOptimise = geolocalisationService.optimiserItineraire(
            points, latDepart, lonDepart);
        
        double distanceTotale = geolocalisationService.calculerDistanceItineraire(itineraireOptimise);
        
        Map<String, Object> resultat = Map.of(
            "itineraire", itineraireOptimise,
            "distanceTotale", distanceTotale,
            "nombrePoints", itineraireOptimise.size()
        );
        
        return ResponseEntity.ok(resultat);
    }

    /**
     * Calculer la distance entre deux points
     */
    @GetMapping("/distance")
    public ResponseEntity<Map<String, Object>> calculerDistance(
            @RequestParam double lat1,
            @RequestParam double lon1,
            @RequestParam double lat2,
            @RequestParam double lon2) {
        
        double distance = geolocalisationService.calculerDistance(lat1, lon1, lat2, lon2);
        
        Map<String, Object> resultat = Map.of(
            "distance", distance,
            "unite", "kilometres"
        );
        
        return ResponseEntity.ok(resultat);
    }

    /**
     * Valider des coordonnées géographiques
     */
    @GetMapping("/valider-coordonnees")
    public ResponseEntity<Map<String, Object>> validerCoordonnees(
            @RequestParam double latitude,
            @RequestParam double longitude) {
        
        boolean valide = geolocalisationService.validerCoordonnees(latitude, longitude);
        
        Map<String, Object> resultat = Map.of(
            "valide", valide,
            "latitude", latitude,
            "longitude", longitude
        );
        
        return ResponseEntity.ok(resultat);
    }

    /**
     * Géocoder une adresse (simulation)
     */
    @GetMapping("/geocoder")
    public ResponseEntity<Map<String, Object>> geocoderAdresse(@RequestParam String adresse) {
        Map<String, Double> coordonnees = geolocalisationService.geocoderAdresse(adresse);
        
        Map<String, Object> resultat = Map.of(
            "adresse", adresse,
            "coordonnees", coordonnees
        );
        
        return ResponseEntity.ok(resultat);
    }
} 