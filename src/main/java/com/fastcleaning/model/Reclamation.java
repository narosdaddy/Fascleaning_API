package com.fastcleaning.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "reclamations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Reclamation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;
    
    @ManyToOne
    @JoinColumn(name = "point_collecte_id")
    private PointCollecte pointCollecte;
    
    @NotBlank
    private String titre;
    
    @NotBlank
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Enumerated(EnumType.STRING)
    private TypeReclamation type;
    
    @Enumerated(EnumType.STRING)
    private StatutReclamation statut = StatutReclamation.OUVERTE;
    
    @Enumerated(EnumType.STRING)
    private PrioriteReclamation priorite = PrioriteReclamation.MOYENNE;
    
    @Column(name = "date_creation")
    private LocalDateTime dateCreation;
    
    @Column(name = "date_resolution")
    private LocalDateTime dateResolution;
    
    @ManyToOne
    @JoinColumn(name = "agent_assigne_id")
    private Utilisateur agentAssigne;
    
    private String reponse;
    
    @Column(name = "date_reponse")
    private LocalDateTime dateReponse;
    
    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
    }
    
    public enum TypeReclamation {
        POINT_COLLECTE_PLEIN,
        COLLECTE_RETARDEE,
        POINT_COLLECTE_ENDOMMAGE,
        ODEUR,
        AUTRE
    }
    
    public enum StatutReclamation {
        OUVERTE,
        EN_COURS,
        RESOLUE,
        FERMEE
    }
    
    public enum PrioriteReclamation {
        BASSE,
        MOYENNE,
        HAUTE,
        URGENTE
    }
} 