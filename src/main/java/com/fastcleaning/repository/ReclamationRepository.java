package com.fastcleaning.repository;

import com.fastcleaning.model.Reclamation;
import com.fastcleaning.model.Reclamation.PrioriteReclamation;
import com.fastcleaning.model.Reclamation.StatutReclamation;
import com.fastcleaning.model.Reclamation.TypeReclamation;
import com.fastcleaning.model.Utilisateur;
import com.fastcleaning.model.PointCollecte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReclamationRepository extends JpaRepository<Reclamation, Long> {
    
    List<Reclamation> findByUtilisateur(Utilisateur utilisateur);
    
    List<Reclamation> findByPointCollecte(PointCollecte pointCollecte);
    
    List<Reclamation> findByStatut(StatutReclamation statut);
    
    List<Reclamation> findByPriorite(PrioriteReclamation priorite);
    
    List<Reclamation> findByType(TypeReclamation type);
    
    List<Reclamation> findByAgentAssigne(Utilisateur agentAssigne);
    
    List<Reclamation> findByUtilisateurAndStatut(Utilisateur utilisateur, StatutReclamation statut);
    
    List<Reclamation> findByDateCreationAfter(LocalDateTime date);
    
    @Query("SELECT r FROM Reclamation r WHERE r.dateCreation BETWEEN :debut AND :fin")
    List<Reclamation> findByPeriode(@Param("debut") LocalDateTime debut, @Param("fin") LocalDateTime fin);
    
    @Query("SELECT r FROM Reclamation r WHERE r.statut = :statut AND r.priorite = :priorite")
    List<Reclamation> findByStatutAndPriorite(@Param("statut") StatutReclamation statut, 
                                              @Param("priorite") PrioriteReclamation priorite);
} 