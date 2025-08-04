package com.fastcleaning.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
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

    // Constructeurs
    public Notification() {}

    // Getters et Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Utilisateur getUtilisateur() {
        return utilisateur;
    }
    
    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }
    
    public String getTitre() {
        return titre;
    }
    
    public void setTitre(String titre) {
        this.titre = titre;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public TypeNotification getType() {
        return type;
    }
    
    public void setType(TypeNotification type) {
        this.type = type;
    }
    
    public LocalDateTime getDateCreation() {
        return dateCreation;
    }
    
    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }
    
    public LocalDateTime getDateLecture() {
        return dateLecture;
    }
    
    public void setDateLecture(LocalDateTime dateLecture) {
        this.dateLecture = dateLecture;
    }
    
    public String getLien() {
        return lien;
    }
    
    public void setLien(String lien) {
        this.lien = lien;
    }
    
    public StatutNotification getStatut() {
        return statut;
    }
    
    public void setStatut(StatutNotification statut) {
        this.statut = statut;
    }
    
} 