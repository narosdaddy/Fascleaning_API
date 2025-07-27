package com.fastcleaning.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "tournees")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Tournee {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    private String nom;
    
    private String description;
    
    @ManyToOne
    @JoinColumn(name = "agent_id")
    private Utilisateur agent;
    
    @ManyToMany
    @JoinTable(
        name = "tournee_points_collecte",
        joinColumns = @JoinColumn(name = "tournee_id"),
        inverseJoinColumns = @JoinColumn(name = "point_collecte_id")
    )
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
} 