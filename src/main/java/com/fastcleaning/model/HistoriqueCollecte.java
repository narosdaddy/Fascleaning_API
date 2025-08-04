package com.fastcleaning.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "historique_collectes")
public class HistoriqueCollecte {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "collecte_id")
    private Collecte collecte;
    
    @ManyToOne
    @JoinColumn(name = "point_collecte_id")
    private PointCollecte pointCollecte;
    
    @ManyToOne
    @JoinColumn(name = "agent_id")
    private Utilisateur agent;
    
    @Column(name = "date_collecte")
    private LocalDateTime dateCollecte;
    
    @Column(name = "quantite_collectee")
    private Double quantiteCollectee;
    
    @Enumerated(EnumType.STRING)
    private Collecte.StatutCollecte statut;
    
    private String observations;
    
    @Column(name = "niveau_avant_collecte")
    private Integer niveauAvantCollecte;
    
    @Column(name = "niveau_apres_collecte")
    private Integer niveauApresCollecte;
    
    @Column(name = "duree_collecte_minutes")
    private Integer dureeCollecteMinutes;
    
    @Column(name = "date_creation")
    private LocalDateTime dateCreation;
    
    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
    }

    // Constructeurs
    public HistoriqueCollecte() {}

    // Getters et Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Collecte getCollecte() {
        return collecte;
    }
    
    public void setCollecte(Collecte collecte) {
        this.collecte = collecte;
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
    
    public Integer getDureeCollecteMinutes() {
        return dureeCollecteMinutes;
    }
    
    public void setDureeCollecteMinutes(Integer dureeCollecteMinutes) {
        this.dureeCollecteMinutes = dureeCollecteMinutes;
    }
    
    public LocalDateTime getDateCreation() {
        return dateCreation;
    }
    
    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }
    
} 