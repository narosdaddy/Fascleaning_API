package com.fastcleaning.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "historique_collectes")
@Data
@NoArgsConstructor
@AllArgsConstructor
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
} 