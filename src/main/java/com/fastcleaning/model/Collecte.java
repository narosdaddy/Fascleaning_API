package com.fastcleaning.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Entity
@Table(name = "collectes")
public class Collecte {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "point_collecte_id")
    @NotNull
    @JsonIgnore
    private PointCollecte pointCollecte;
    
    @ManyToOne
    @JoinColumn(name = "agent_id")
    @NotNull
    @JsonIgnore
    private Utilisateur agent;
    
    @ManyToOne
    @JoinColumn(name = "tournee_id")
    @JsonIgnore
    private Tournee tournee;
    
    @Column(name = "date_collecte")
    private LocalDateTime dateCollecte;
    
    @Column(name = "quantite_collectee")
    private Double quantiteCollectee;
    
    @Enumerated(EnumType.STRING)
    private StatutCollecte statut = StatutCollecte.PLANIFIEE;
    
    private String observations;
    
    @Column(name = "niveau_avant_collecte")
    private Integer niveauAvantCollecte;
    
    @Column(name = "niveau_apres_collecte")
    private Integer niveauApresCollecte;
    
    @Column(name = "date_creation")
    private LocalDateTime dateCreation;
    
    private boolean actif = true;
    
    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
    }
    
    public enum StatutCollecte {
        PLANIFIEE,
        EN_COURS,
        TERMINEE,
        ANNULEE,
        PROBLEME
    }

    // Constructeurs
    public Collecte() {}

    // Getters et Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public PointCollecte getPointCollecte() {
        return pointCollecte;
    }
    
    public void setPointCollecte(PointCollecte pointCollecte) {
        this.pointCollecte = pointCollecte;
    }
    
    public Utilisateur getAgent() {
        return agent;
    }
    
    public void setAgent(Utilisateur agent) {
        this.agent = agent;
    }
    
    public Tournee getTournee() {
        return tournee;
    }
    
    public void setTournee(Tournee tournee) {
        this.tournee = tournee;
    }
    
    public LocalDateTime getDateCollecte() {
        return dateCollecte;
    }
    
    public void setDateCollecte(LocalDateTime dateCollecte) {
        this.dateCollecte = dateCollecte;
    }
    
    public Double getQuantiteCollectee() {
        return quantiteCollectee;
    }
    
    public void setQuantiteCollectee(Double quantiteCollectee) {
        this.quantiteCollectee = quantiteCollectee;
    }
    
    public String getObservations() {
        return observations;
    }
    
    public void setObservations(String observations) {
        this.observations = observations;
    }
    
    public Integer getNiveauAvantCollecte() {
        return niveauAvantCollecte;
    }
    
    public void setNiveauAvantCollecte(Integer niveauAvantCollecte) {
        this.niveauAvantCollecte = niveauAvantCollecte;
    }
    
    public Integer getNiveauApresCollecte() {
        return niveauApresCollecte;
    }
    
    public void setNiveauApresCollecte(Integer niveauApresCollecte) {
        this.niveauApresCollecte = niveauApresCollecte;
    }
    
    public LocalDateTime getDateCreation() {
        return dateCreation;
    }
    
    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }
    
    public StatutCollecte getStatut() {
        return statut;
    }
    
    public void setStatut(StatutCollecte statut) {
        this.statut = statut;
    }
    
    public boolean isActif() {
        return actif;
    }
    
    public void setActif(boolean actif) {
        this.actif = actif;
    }
    
} 