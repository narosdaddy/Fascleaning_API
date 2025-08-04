package com.fastcleaning.service;

import com.fastcleaning.model.Notification;
import com.fastcleaning.model.Notification.StatutNotification;
import com.fastcleaning.model.Notification.TypeNotification;
import com.fastcleaning.model.Utilisateur;
import com.fastcleaning.repository.NotificationRepository;
import com.fastcleaning.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class NotificationService {
    
    @Autowired
    private NotificationRepository notificationRepository;
    
    @Autowired
    private UtilisateurRepository utilisateurRepository;
    
    @Autowired
    private WebSocketService webSocketService;
    
    // Récupérer toutes les notifications
    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }
    
    // Récupérer une notification par ID
    public Optional<Notification> getNotificationById(Long id) {
        return notificationRepository.findById(id);
    }
    
    // Récupérer les notifications d'un utilisateur
    public List<Notification> getNotificationsByUtilisateur(Long utilisateurId) {
        Optional<Utilisateur> utilisateur = utilisateurRepository.findById(utilisateurId);
        return utilisateur.map(notificationRepository::findByUtilisateur).orElse(List.of());
    }
    
    // Récupérer les notifications non lues d'un utilisateur
    public List<Notification> getNotificationsNonLuesByUtilisateur(Long utilisateurId) {
        Optional<Utilisateur> utilisateur = utilisateurRepository.findById(utilisateurId);
        return utilisateur.map(u -> notificationRepository.findByUtilisateurAndStatut(u, StatutNotification.NON_LUE)).orElse(List.of());
    }
    
    // Récupérer les notifications par type
    public List<Notification> getNotificationsByType(TypeNotification type) {
        return notificationRepository.findByType(type);
    }
    
    // Récupérer les notifications par statut
    public List<Notification> getNotificationsByStatut(StatutNotification statut) {
        return notificationRepository.findByStatut(statut);
    }
    
    // Récupérer les notifications récentes (7 derniers jours)
    public List<Notification> getNotificationsRecentes() {
        LocalDateTime dateLimite = LocalDateTime.now().minusDays(7);
        return notificationRepository.findByDateCreationAfter(dateLimite);
    }
    
    // Créer une nouvelle notification
    public Notification createNotification(Notification notification) {
        // Vérifier que l'utilisateur existe
        if (notification.getUtilisateur() != null && notification.getUtilisateur().getId() != null) {
            Optional<Utilisateur> utilisateur = utilisateurRepository.findById(notification.getUtilisateur().getId());
            if (utilisateur.isEmpty()) {
                throw new RuntimeException("Utilisateur non trouvé");
            }
        }
        
        // Définir le statut par défaut
        if (notification.getStatut() == null) {
            notification.setStatut(StatutNotification.NON_LUE);
        }
        
        Notification savedNotification = notificationRepository.save(notification);
        
        // Envoyer la notification via WebSocket
        if (savedNotification.getUtilisateur() != null) {
            webSocketService.sendNotificationToUser(savedNotification.getUtilisateur().getId(), savedNotification);
        }
        
        return savedNotification;
    }
    
    // Créer une notification système pour tous les utilisateurs
    public void createNotificationSysteme(String titre, String message, String lien) {
        List<Utilisateur> utilisateurs = utilisateurRepository.findAll();
        
        for (Utilisateur utilisateur : utilisateurs) {
            Notification notification = new Notification();
            notification.setUtilisateur(utilisateur);
            notification.setTitre(titre);
            notification.setMessage(message);
            notification.setType(TypeNotification.SYSTEME);
            notification.setStatut(StatutNotification.NON_LUE);
            notification.setLien(lien);
            
            notificationRepository.save(notification);
        }
    }
    
    // Créer une notification pour les agents
    public void createNotificationAgents(String titre, String message, String lien) {
        List<Utilisateur> agents = utilisateurRepository.findByRole(com.fastcleaning.model.Role.AGENT);
        
        for (Utilisateur agent : agents) {
            Notification notification = new Notification();
            notification.setUtilisateur(agent);
            notification.setTitre(titre);
            notification.setMessage(message);
            notification.setType(TypeNotification.TOURNEE_ASSIGNEE);
            notification.setStatut(StatutNotification.NON_LUE);
            notification.setLien(lien);
            
            notificationRepository.save(notification);
        }
    }
    
    // Marquer une notification comme lue
    public Notification marquerCommeLue(Long id) {
        Optional<Notification> notificationOpt = notificationRepository.findById(id);
        if (notificationOpt.isEmpty()) {
            throw new RuntimeException("Notification non trouvée");
        }
        
        Notification notification = notificationOpt.get();
        notification.setStatut(StatutNotification.LUE);
        notification.setDateLecture(LocalDateTime.now());
        
        return notificationRepository.save(notification);
    }
    
    // Marquer toutes les notifications d'un utilisateur comme lues
    public void marquerToutesCommeLues(Long utilisateurId) {
        Optional<Utilisateur> utilisateur = utilisateurRepository.findById(utilisateurId);
        if (utilisateur.isPresent()) {
            List<Notification> notifications = notificationRepository.findByUtilisateurAndStatut(utilisateur.get(), StatutNotification.NON_LUE);
            for (Notification notification : notifications) {
                notification.setStatut(StatutNotification.LUE);
                notification.setDateLecture(LocalDateTime.now());
                notificationRepository.save(notification);
            }
        }
    }
    
    // Archiver une notification
    public Notification archiverNotification(Long id) {
        Optional<Notification> notificationOpt = notificationRepository.findById(id);
        if (notificationOpt.isEmpty()) {
            throw new RuntimeException("Notification non trouvée");
        }
        
        Notification notification = notificationOpt.get();
        notification.setStatut(StatutNotification.ARCHIVEE);
        
        return notificationRepository.save(notification);
    }
    
    // Supprimer une notification
    public void deleteNotification(Long id) {
        notificationRepository.deleteById(id);
    }
    
    // Supprimer les notifications archivées d'un utilisateur
    public void deleteNotificationsArchivees(Long utilisateurId) {
        Optional<Utilisateur> utilisateur = utilisateurRepository.findById(utilisateurId);
        if (utilisateur.isPresent()) {
            List<Notification> notifications = notificationRepository.findByUtilisateurAndStatut(utilisateur.get(), StatutNotification.ARCHIVEE);
            for (Notification notification : notifications) {
                notificationRepository.delete(notification);
            }
        }
    }
    
    // Récupérer les statistiques des notifications
    public Object getStatistiquesNotifications() {
        List<Notification> notificationsDuMois = notificationRepository.findByDateCreationAfter(
            LocalDateTime.now().minusDays(30)
        );
        
        long totalNotifications = notificationsDuMois.size();
        long notificationsNonLues = notificationsDuMois.stream()
                .filter(n -> n.getStatut() == StatutNotification.NON_LUE)
                .count();
        long notificationsLues = notificationsDuMois.stream()
                .filter(n -> n.getStatut() == StatutNotification.LUE)
                .count();
        long notificationsArchivees = notificationsDuMois.stream()
                .filter(n -> n.getStatut() == StatutNotification.ARCHIVEE)
                .count();
        
        return new Object() {
            public final long total = totalNotifications;
            public final long nonLues = notificationsNonLues;
            public final long lues = notificationsLues;
            public final long archivees = notificationsArchivees;
        };
    }
    
    // Récupérer le nombre de notifications non lues d'un utilisateur
    public long getNombreNotificationsNonLues(Long utilisateurId) {
        Optional<Utilisateur> utilisateur = utilisateurRepository.findById(utilisateurId);
        if (utilisateur.isPresent()) {
            return notificationRepository.countByUtilisateurAndStatut(utilisateur.get(), StatutNotification.NON_LUE);
        }
        return 0;
    }
} 