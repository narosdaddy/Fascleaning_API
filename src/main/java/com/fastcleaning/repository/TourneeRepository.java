package com.fastcleaning.repository;

import com.fastcleaning.model.Tournee;
import com.fastcleaning.model.Tournee.StatutTournee;
import com.fastcleaning.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TourneeRepository extends JpaRepository<Tournee, Long> {
    
    List<Tournee> findByAgent(Utilisateur agent);
    
    List<Tournee> findByStatut(StatutTournee statut);
    
    List<Tournee> findByAgentAndStatut(Utilisateur agent, StatutTournee statut);
    
    @Query("SELECT t FROM Tournee t WHERE t.datePlanification BETWEEN :debut AND :fin")
    List<Tournee> findByPeriode(@Param("debut") LocalDateTime debut, @Param("fin") LocalDateTime fin);
    
    @Query("SELECT t FROM Tournee t WHERE t.agent = :agent AND t.datePlanification >= :date")
    List<Tournee> findByAgentAndDateFutur(@Param("agent") Utilisateur agent, @Param("date") LocalDateTime date);
    
    @Query("SELECT t FROM Tournee t WHERE t.statut = :statut AND t.datePlanification >= :date")
    List<Tournee> findByStatutAndDateFutur(@Param("statut") StatutTournee statut, @Param("date") LocalDateTime date);
    
    @Query("SELECT t FROM Tournee t WHERE t.nom LIKE %:keyword% OR t.description LIKE %:keyword%")
    List<Tournee> findByKeyword(@Param("keyword") String keyword);
} 