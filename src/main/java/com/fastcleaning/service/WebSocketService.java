package com.fastcleaning.service;

import com.fastcleaning.model.Notification;
import com.fastcleaning.model.Utilisateur;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WebSocketService {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    /**
     * Envoyer une notification à un utilisateur spécifique
     */
    public void sendNotificationToUser(Long userId, Notification notification) {
        messagingTemplate.convertAndSendToUser(
            userId.toString(),
            "/queue/notifications",
            notification
        );
    }

    /**
     * Envoyer une notification à tous les utilisateurs
     */
    public void sendNotificationToAll(Notification notification) {
        messagingTemplate.convertAndSend("/topic/notifications", notification);
    }

    /**
     * Envoyer une notification aux agents
     */
    public void sendNotificationToAgents(Notification notification) {
        messagingTemplate.convertAndSend("/topic/agents", notification);
    }

    /**
     * Envoyer une notification aux administrateurs
     */
    public void sendNotificationToAdmins(Notification notification) {
        messagingTemplate.convertAndSend("/topic/admins", notification);
    }

    /**
     * Envoyer une mise à jour de statistiques
     */
    public void sendStatsUpdate(Object stats) {
        messagingTemplate.convertAndSend("/topic/stats", stats);
    }

    /**
     * Envoyer une mise à jour de collectes
     */
    public void sendCollecteUpdate(Object collecte) {
        messagingTemplate.convertAndSend("/topic/collectes", collecte);
    }

    /**
     * Envoyer une mise à jour de tournées
     */
    public void sendTourneeUpdate(Object tournee) {
        messagingTemplate.convertAndSend("/topic/tournees", tournee);
    }

    /**
     * Envoyer une alerte urgente
     */
    public void sendUrgentAlert(String message) {
        messagingTemplate.convertAndSend("/topic/alerts", message);
    }
} 