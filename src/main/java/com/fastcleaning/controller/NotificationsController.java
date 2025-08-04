package com.fastcleaning.controller;

import com.fastcleaning.model.Notification;
import com.fastcleaning.model.Notification.StatutNotification;
import com.fastcleaning.model.Notification.TypeNotification;
import com.fastcleaning.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/notifications")
public class NotificationsController {
    
    @Autowired
    private NotificationService notificationService;
    
    // Endpoints accessibles à tous les utilisateurs authentifiés
    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT') or hasRole('CLIENT')")
    public ResponseEntity<List<Notification>> getAllNotifications() {
        List<Notification> notifications = notificationService.getAllNotifications();
        return ResponseEntity.ok(notifications);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT') or hasRole('CLIENT')")
    public ResponseEntity<Notification> getNotificationById(@PathVariable Long id) {
        Optional<Notification> notification = notificationService.getNotificationById(id);
        return notification.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/utilisateur/{utilisateurId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT') or hasRole('CLIENT')")
    public ResponseEntity<List<Notification>> getNotificationsByUtilisateur(@PathVariable Long utilisateurId) {
        List<Notification> notifications = notificationService.getNotificationsByUtilisateur(utilisateurId);
        return ResponseEntity.ok(notifications);
    }
    
    @GetMapping("/utilisateur/{utilisateurId}/non-lues")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT') or hasRole('CLIENT')")
    public ResponseEntity<List<Notification>> getNotificationsNonLuesByUtilisateur(@PathVariable Long utilisateurId) {
        List<Notification> notifications = notificationService.getNotificationsNonLuesByUtilisateur(utilisateurId);
        return ResponseEntity.ok(notifications);
    }
    
    @GetMapping("/type/{type}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<Notification>> getNotificationsByType(@PathVariable TypeNotification type) {
        List<Notification> notifications = notificationService.getNotificationsByType(type);
        return ResponseEntity.ok(notifications);
    }
    
    @GetMapping("/statut/{statut}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<Notification>> getNotificationsByStatut(@PathVariable StatutNotification statut) {
        List<Notification> notifications = notificationService.getNotificationsByStatut(statut);
        return ResponseEntity.ok(notifications);
    }
    
    @GetMapping("/recentes")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<List<Notification>> getNotificationsRecentes() {
        List<Notification> notifications = notificationService.getNotificationsRecentes();
        return ResponseEntity.ok(notifications);
    }
    
    @GetMapping("/statistiques")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Object> getStatistiquesNotifications() {
        Object statistiques = notificationService.getStatistiquesNotifications();
        return ResponseEntity.ok(statistiques);
    }
    
    @GetMapping("/utilisateur/{utilisateurId}/nombre-non-lues")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT') or hasRole('CLIENT')")
    public ResponseEntity<Long> getNombreNotificationsNonLues(@PathVariable Long utilisateurId) {
        long nombre = notificationService.getNombreNotificationsNonLues(utilisateurId);
        return ResponseEntity.ok(nombre);
    }
    
    // Endpoints accessibles uniquement aux ADMIN et AGENT
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Notification> createNotification(@RequestBody Notification notification) {
        try {
            Notification createdNotification = notificationService.createNotification(notification);
            return ResponseEntity.ok(createdNotification);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    @PostMapping("/systeme")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> createNotificationSysteme(@RequestBody Map<String, String> requestBody) {
        try {
            String titre = requestBody.get("titre");
            String message = requestBody.get("message");
            String lien = requestBody.get("lien");
            
            notificationService.createNotificationSysteme(titre, message, lien);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PostMapping("/agents")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> createNotificationAgents(@RequestBody Map<String, String> requestBody) {
        try {
            String titre = requestBody.get("titre");
            String message = requestBody.get("message");
            String lien = requestBody.get("lien");
            
            notificationService.createNotificationAgents(titre, message, lien);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PatchMapping("/{id}/marquer-lue")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT') or hasRole('CLIENT')")
    public ResponseEntity<Notification> marquerCommeLue(@PathVariable Long id) {
        try {
            Notification notification = notificationService.marquerCommeLue(id);
            return ResponseEntity.ok(notification);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    @PatchMapping("/utilisateur/{utilisateurId}/marquer-toutes-lues")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT') or hasRole('CLIENT')")
    public ResponseEntity<Void> marquerToutesCommeLues(@PathVariable Long utilisateurId) {
        try {
            notificationService.marquerToutesCommeLues(utilisateurId);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PatchMapping("/{id}/archiver")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AGENT')")
    public ResponseEntity<Notification> archiverNotification(@PathVariable Long id) {
        try {
            Notification notification = notificationService.archiverNotification(id);
            return ResponseEntity.ok(notification);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    // Endpoints accessibles uniquement aux ADMIN
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteNotification(@PathVariable Long id) {
        try {
            notificationService.deleteNotification(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @DeleteMapping("/utilisateur/{utilisateurId}/archivees")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteNotificationsArchivees(@PathVariable Long utilisateurId) {
        try {
            notificationService.deleteNotificationsArchivees(utilisateurId);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
} 