package com.fastcleaning.service;

import com.fastcleaning.model.PointCollecte;
import com.fastcleaning.model.Utilisateur;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
public class GeolocalisationService {

    /**
     * Calculer la distance entre deux points (formule de Haversine)
     */
    public double calculerDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Rayon de la Terre en kilomètres

        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return R * c;
    }

    /**
     * Trouver les points de collecte dans un rayon donné
     */
    public List<PointCollecte> trouverPointsDansRayon(List<PointCollecte> points, double latCentre, double lonCentre, double rayonKm) {
        return points.stream()
                .filter(point -> calculerDistance(latCentre, lonCentre, point.getLatitude(), point.getLongitude()) <= rayonKm)
                .toList();
    }

    /**
     * Trouver le point de collecte le plus proche
     */
    public PointCollecte trouverPointLePlusProche(List<PointCollecte> points, double lat, double lon) {
        if (points.isEmpty()) {
            return null;
        }

        return points.stream()
                .min((p1, p2) -> {
                    double dist1 = calculerDistance(lat, lon, p1.getLatitude(), p1.getLongitude());
                    double dist2 = calculerDistance(lat, lon, p2.getLatitude(), p2.getLongitude());
                    return Double.compare(dist1, dist2);
                })
                .orElse(null);
    }

    /**
     * Calculer les statistiques géographiques
     */
    public Map<String, Object> calculerStatistiquesGeographiques(List<PointCollecte> points) {
        Map<String, Object> stats = new HashMap<>();
        
        if (points.isEmpty()) {
            return stats;
        }

        // Calculer le centre géographique
        double latMoyenne = points.stream().mapToDouble(PointCollecte::getLatitude).average().orElse(0);
        double lonMoyenne = points.stream().mapToDouble(PointCollecte::getLongitude).average().orElse(0);
        
        // Trouver les coordonnées min/max
        double latMin = points.stream().mapToDouble(PointCollecte::getLatitude).min().orElse(0);
        double latMax = points.stream().mapToDouble(PointCollecte::getLatitude).max().orElse(0);
        double lonMin = points.stream().mapToDouble(PointCollecte::getLongitude).min().orElse(0);
        double lonMax = points.stream().mapToDouble(PointCollecte::getLongitude).max().orElse(0);

        stats.put("centre", Map.of("lat", latMoyenne, "lon", lonMoyenne));
        stats.put("bounds", Map.of(
            "south", latMin,
            "north", latMax,
            "west", lonMin,
            "east", lonMax
        ));
        stats.put("totalPoints", points.size());
        
        return stats;
    }

    /**
     * Optimiser l'itinéraire entre plusieurs points (algorithme du plus proche voisin)
     */
    public List<PointCollecte> optimiserItineraire(List<PointCollecte> points, double latDepart, double lonDepart) {
        if (points.isEmpty()) {
            return List.of();
        }

        List<PointCollecte> itineraire = new java.util.ArrayList<>();
        List<PointCollecte> pointsRestants = new java.util.ArrayList<>(points);
        
        // Point de départ
        PointCollecte pointActuel = trouverPointLePlusProche(pointsRestants, latDepart, lonDepart);
        if (pointActuel != null) {
            itineraire.add(pointActuel);
            pointsRestants.remove(pointActuel);
        }

        // Construire l'itinéraire
        while (!pointsRestants.isEmpty()) {
            PointCollecte prochain = trouverPointLePlusProche(
                pointsRestants, 
                pointActuel.getLatitude(), 
                pointActuel.getLongitude()
            );
            
            if (prochain != null) {
                itineraire.add(prochain);
                pointsRestants.remove(prochain);
                pointActuel = prochain;
            } else {
                break;
            }
        }

        return itineraire;
    }

    /**
     * Calculer la distance totale d'un itinéraire
     */
    public double calculerDistanceItineraire(List<PointCollecte> itineraire) {
        if (itineraire.size() < 2) {
            return 0;
        }

        double distanceTotale = 0;
        for (int i = 0; i < itineraire.size() - 1; i++) {
            PointCollecte point1 = itineraire.get(i);
            PointCollecte point2 = itineraire.get(i + 1);
            distanceTotale += calculerDistance(
                point1.getLatitude(), point1.getLongitude(),
                point2.getLatitude(), point2.getLongitude()
            );
        }

        return distanceTotale;
    }

    /**
     * Valider les coordonnées géographiques
     */
    public boolean validerCoordonnees(double latitude, double longitude) {
        return latitude >= -90 && latitude <= 90 && 
               longitude >= -180 && longitude <= 180;
    }

    /**
     * Convertir une adresse en coordonnées (géocodage inversé simulé)
     */
    public Map<String, Double> geocoderAdresse(String adresse) {
        // Simulation de géocodage - dans un vrai projet, utiliser un service comme Nominatim
        Map<String, Double> coordonnees = new HashMap<>();
        
        // Coordonnées par défaut pour Paris
        coordonnees.put("latitude", 48.8566);
        coordonnees.put("longitude", 2.3522);
        
        return coordonnees;
    }
} 