package com.fastcleaning.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "tournees")
public class Tournee {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    private String nom;
    
    private String description;
    
    @ManyToOne
    @JoinColumn(name = "agent_id")
    @JsonIgnore
    private Utilisateur agent;
    
    @ManyToMany
    @JoinTable(
        name = "tournee_points_collecte",
        joinColumns = @JoinColumn(name = "tournee_id"),
        inverseJoinColumns = @JoinColumn(name = "point_collecte_id")
    )
    @JsonIgnore
    private List<PointCollecte> pointsCollecte;
    
    @Column(name = "date_planification")
    private LocalDateTime datePlanification;
    
    @Column(name = "date_debut")
    private LocalDateTime dateDebut;
    
    @Column(name = "date_fin")
    private LocalDateTime dateFin;
    
    @Enumerated(EnumType.STRING)
    private StatutTournee statut = StatutTournee.PLANIFIEE;
    
    @Column(name = "date_creation")
    private LocalDateTime dateCreation;
    
    private boolean actif = true;
    
    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
    }
    
    public enum StatutTournee {
        PLANIFIEE,
        EN_COURS,
        TERMINEE,
        ANNULEE
    }

    // Constructeurs
    public Tournee() {}

    // Getters et Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getNom() {
        return nom;
    }
    
    public void setNom(String nom) {
        this.nom = nom;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Utilisateur getAgent() {
        return agent;
    }
    
    public void setAgent(Utilisateur agent) {
        this.agent = agent;
    }
    
    public List<PointCollecte> getPointsCollecte() {
        return pointsCollecte;
    }
    
    public void setPointsCollecte(List<PointCollecte> pointsCollecte) {
        this.pointsCollecte = pointsCollecte;
    }
    
    public LocalDateTime getDatePlanification() {
        return datePlanification;
    }
    
    public void setDatePlanification(LocalDateTime datePlanification) {
        this.datePlanification = datePlanification;
    }
    
    public LocalDateTime getDateDebut() {
        return dateDebut;
    }
    
    public void setDateDebut(LocalDateTime dateDebut) {
        this.dateDebut = dateDebut;
    }
    
    public LocalDateTime getDateFin() {
        return dateFin;
    }
    
    public void setDateFin(LocalDateTime dateFin) {
        this.dateFin = dateFin;
    }
    
    public LocalDateTime getDateCreation() {
        return dateCreation;
    }
    
    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }
    
    public StatutTournee getStatut() {
        return statut;
    }
    
    public void setStatut(StatutTournee statut) {
        this.statut = statut;
    }
    
    public boolean isActif() {
        return actif;
    }
    
    public void setActif(boolean actif) {
        this.actif = actif;
    }
    
} 