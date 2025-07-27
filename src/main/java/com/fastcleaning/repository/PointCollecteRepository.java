package com.fastcleaning.repository;

import com.fastcleaning.model.PointCollecte;
import com.fastcleaning.model.PointCollecte.TypeDechet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PointCollecteRepository extends JpaRepository<PointCollecte, Long> {
    
    List<PointCollecte> findByTypeDechet(TypeDechet typeDechet);
    
    List<PointCollecte> findByActif(boolean actif);
    
    @Query("SELECT pc FROM PointCollecte pc WHERE pc.niveauRemplissage >= :seuil")
    List<PointCollecte> findByNiveauRemplissageSuperieur(@Param("seuil") Integer seuil);
    
    @Query("SELECT pc FROM PointCollecte pc WHERE pc.derniereCollecte < :date OR pc.derniereCollecte IS NULL")
    List<PointCollecte> findByDerniereCollecteAnterieure(@Param("date") LocalDateTime date);
    
    @Query("SELECT pc FROM PointCollecte pc WHERE " +
           "SQRT(POWER(pc.latitude - :lat, 2) + POWER(pc.longitude - :lng, 2)) <= :rayon")
    List<PointCollecte> findByProximite(@Param("lat") Double latitude, 
                                       @Param("lng") Double longitude, 
                                       @Param("rayon") Double rayon);
    
    @Query("SELECT pc FROM PointCollecte pc WHERE pc.nom LIKE %:keyword% OR pc.adresse LIKE %:keyword%")
    List<PointCollecte> findByKeyword(@Param("keyword") String keyword);
} 