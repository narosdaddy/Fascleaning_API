package com.fastcleaning.repository;

import com.fastcleaning.model.HistoriqueCollecte;
import com.fastcleaning.model.PointCollecte;
import com.fastcleaning.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface HistoriqueCollecteRepository extends JpaRepository<HistoriqueCollecte, Long> {
    
    List<HistoriqueCollecte> findByPointCollecte(PointCollecte pointCollecte);
    
    List<HistoriqueCollecte> findByAgent(Utilisateur agent);
    
    @Query("SELECT hc FROM HistoriqueCollecte hc WHERE hc.dateCollecte BETWEEN :debut AND :fin")
    List<HistoriqueCollecte> findByPeriode(@Param("debut") LocalDateTime debut, @Param("fin") LocalDateTime fin);
    
    @Query("SELECT hc FROM HistoriqueCollecte hc WHERE hc.pointCollecte = :pointCollecte ORDER BY hc.dateCollecte DESC")
    List<HistoriqueCollecte> findByPointCollecteOrderByDate(@Param("pointCollecte") PointCollecte pointCollecte);
    
    @Query("SELECT hc FROM HistoriqueCollecte hc WHERE hc.agent = :agent ORDER BY hc.dateCollecte DESC")
    List<HistoriqueCollecte> findByAgentOrderByDate(@Param("agent") Utilisateur agent);
    
    @Query("SELECT AVG(hc.quantiteCollectee) FROM HistoriqueCollecte hc WHERE hc.pointCollecte = :pointCollecte")
    Double getMoyenneQuantiteByPointCollecte(@Param("pointCollecte") PointCollecte pointCollecte);
} 