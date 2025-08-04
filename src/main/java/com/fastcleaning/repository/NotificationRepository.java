package com.fastcleaning.repository;

import com.fastcleaning.model.Notification;
import com.fastcleaning.model.Notification.StatutNotification;
import com.fastcleaning.model.Notification.TypeNotification;
import com.fastcleaning.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    List<Notification> findByUtilisateur(Utilisateur utilisateur);
    
    List<Notification> findByUtilisateurAndStatut(Utilisateur utilisateur, StatutNotification statut);
    
    List<Notification> findByType(TypeNotification type);
    
    List<Notification> findByStatut(StatutNotification statut);
    
    List<Notification> findByDateCreationAfter(LocalDateTime date);
    
    @Query("SELECT n FROM Notification n WHERE n.utilisateur = :utilisateur AND n.dateCreation >= :date")
    List<Notification> findByUtilisateurAndDateRecente(@Param("utilisateur") Utilisateur utilisateur, 
                                                       @Param("date") LocalDateTime date);
    
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.utilisateur = :utilisateur AND n.statut = 'NON_LUE'")
    Long countNonLuesByUtilisateur(@Param("utilisateur") Utilisateur utilisateur);
    
    Long countByUtilisateurAndStatut(Utilisateur utilisateur, StatutNotification statut);
} 