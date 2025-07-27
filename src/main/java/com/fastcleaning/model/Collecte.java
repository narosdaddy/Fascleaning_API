package com.fastcleaning.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "collectes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Collecte {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "point_collecte_id")
    @NotNull
    private PointCollecte pointCollecte;
    
    @ManyToOne
    @JoinColumn(name = "agent_id")
    @NotNull
    private Utilisateur agent;
    
    @ManyToOne
    @JoinColumn(name = "tournee_id")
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
} 