package com.fastcleaning.controller;

import com.fastcleaning.model.Notification;
import com.fastcleaning.service.WebSocketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
public class WebSocketController {

    @Autowired
    private WebSocketService webSocketService;

    /**
     * Endpoint pour envoyer une notification à tous les utilisateurs
     */
    @MessageMapping("/send-notification")
    @SendTo("/topic/notifications")
    public Notification sendNotification(Notification notification) {
        return notification;
    }

    /**
     * Endpoint pour envoyer une alerte
     */
    @MessageMapping("/send-alert")
    @SendTo("/topic/alerts")
    public String sendAlert(String message) {
        return message;
    }

    /**
     * Endpoint pour envoyer une mise à jour de statistiques
     */
    @MessageMapping("/send-stats")
    @SendTo("/topic/stats")
    public Object sendStats(Object stats) {
        return stats;
    }
} 