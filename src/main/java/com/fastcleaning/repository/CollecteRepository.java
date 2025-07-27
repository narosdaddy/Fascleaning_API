package com.fastcleaning.repository;

import com.fastcleaning.model.Collecte;
import com.fastcleaning.model.Collecte.StatutCollecte;
import com.fastcleaning.model.PointCollecte;
import com.fastcleaning.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CollecteRepository extends JpaRepository<Collecte, Long> {
    
    List<Collecte> findByPointCollecte(PointCollecte pointCollecte);
    
    List<Collecte> findByAgent(Utilisateur agent);
    
    List<Collecte> findByStatut(StatutCollecte statut);
    
    List<Collecte> findByPointCollecteAndStatut(PointCollecte pointCollecte, StatutCollecte statut);
    
    List<Collecte> findByAgentAndStatut(Utilisateur agent, StatutCollecte statut);
    
    @Query("SELECT c FROM Collecte c WHERE c.dateCollecte BETWEEN :debut AND :fin")
    List<Collecte> findByPeriode(@Param("debut") LocalDateTime debut, @Param("fin") LocalDateTime fin);
    
    @Query("SELECT c FROM Collecte c WHERE c.pointCollecte = :pointCollecte AND c.dateCollecte >= :date")
    List<Collecte> findByPointCollecteAndDateFutur(@Param("pointCollecte") PointCollecte pointCollecte, 
                                                   @Param("date") LocalDateTime date);
    
    @Query("SELECT c FROM Collecte c WHERE c.agent = :agent AND c.dateCollecte >= :date")
    List<Collecte> findByAgentAndDateFutur(@Param("agent") Utilisateur agent, @Param("date") LocalDateTime date);
    
    @Query("SELECT c FROM Collecte c WHERE c.quantiteCollectee > 0 ORDER BY c.quantiteCollectee DESC")
    List<Collecte> findTopCollectes();
} 