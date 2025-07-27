package com.fastcleaning.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;
    
    @NotBlank
    private String titre;
    
    @NotBlank
    private String message;
    
    @Enumerated(EnumType.STRING)
    private TypeNotification type;
    
    @Enumerated(EnumType.STRING)
    private StatutNotification statut = StatutNotification.NON_LUE;
    
    @Column(name = "date_creation")
    private LocalDateTime dateCreation;
    
    @Column(name = "date_lecture")
    private LocalDateTime dateLecture;
    
    private String lien;
    
    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
    }
    
    public enum TypeNotification {
        COLLECTE_PLANIFIEE,
        COLLECTE_TERMINEE,
        PROBLEME_DETECTE,
        TOURNEE_ASSIGNEE,
        RAPPEL,
        SYSTEME
    }
    
    public enum StatutNotification {
        NON_LUE,
        LUE,
        ARCHIVEE
    }
} 