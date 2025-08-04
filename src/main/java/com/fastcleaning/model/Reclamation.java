package com.fastcleaning.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

@Entity
@Table(name = "reclamations")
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

    // Constructeurs
    public Reclamation() {}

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
    
    public PointCollecte getPointCollecte() {
        return pointCollecte;
    }
    
    public void setPointCollecte(PointCollecte pointCollecte) {
        this.pointCollecte = pointCollecte;
    }
    
    public String getTitre() {
        return titre;
    }
    
    public void setTitre(String titre) {
        this.titre = titre;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public TypeReclamation getType() {
        return type;
    }
    
    public void setType(TypeReclamation type) {
        this.type = type;
    }
    
    public LocalDateTime getDateCreation() {
        return dateCreation;
    }
    
    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }
    
    public LocalDateTime getDateResolution() {
        return dateResolution;
    }
    
    public void setDateResolution(LocalDateTime dateResolution) {
        this.dateResolution = dateResolution;
    }
    
    public Utilisateur getAgentAssigne() {
        return agentAssigne;
    }
    
    public void setAgentAssigne(Utilisateur agentAssigne) {
        this.agentAssigne = agentAssigne;
    }
    
    public String getReponse() {
        return reponse;
    }
    
    public void setReponse(String reponse) {
        this.reponse = reponse;
    }
    
    public LocalDateTime getDateReponse() {
        return dateReponse;
    }
    
    public void setDateReponse(LocalDateTime dateReponse) {
        this.dateReponse = dateReponse;
    }
    
    public StatutReclamation getStatut() {
        return statut;
    }
    
    public void setStatut(StatutReclamation statut) {
        this.statut = statut;
    }
    
    public PrioriteReclamation getPriorite() {
        return priorite;
    }
    
    public void setPriorite(PrioriteReclamation priorite) {
        this.priorite = priorite;
    }
    
} 