package com.fastcleaning.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Entity
@Table(name = "points_collecte")
public class PointCollecte {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    private String nom;
    
    @NotBlank
    private String adresse;
    
    @NotNull
    private Double latitude;
    
    @NotNull
    private Double longitude;
    
    private String description;
    
    @Enumerated(EnumType.STRING)
    private TypeDechet typeDechet;
    
    private Integer capaciteMax;
    
    private Integer niveauRemplissage;
    
    @Column(name = "date_creation")
    private LocalDateTime dateCreation;
    
    @Column(name = "derniere_collecte")
    private LocalDateTime derniereCollecte;
    
    private boolean actif = true;
    
    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
    }
    
    public enum TypeDechet {
        ORDURES_MENAGERES,
        RECYCLAGE,
        VERRE,
        ORGANIQUE,
        DANGEREUX
    }

    // Constructeurs
    public PointCollecte() {}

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
    
    public String getAdresse() {
        return adresse;
    }
    
    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }
    
    public Double getLatitude() {
        return latitude;
    }
    
    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }
    
    public Double getLongitude() {
        return longitude;
    }
    
    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public TypeDechet getTypeDechet() {
        return typeDechet;
    }
    
    public void setTypeDechet(TypeDechet typeDechet) {
        this.typeDechet = typeDechet;
    }
    
    public Integer getCapaciteMax() {
        return capaciteMax;
    }
    
    public void setCapaciteMax(Integer capaciteMax) {
        this.capaciteMax = capaciteMax;
    }
    
    public Integer getNiveauRemplissage() {
        return niveauRemplissage;
    }
    
    public void setNiveauRemplissage(Integer niveauRemplissage) {
        this.niveauRemplissage = niveauRemplissage;
    }
    
    public LocalDateTime getDateCreation() {
        return dateCreation;
    }
    
    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }
    
    public LocalDateTime getDerniereCollecte() {
        return derniereCollecte;
    }
    
    public void setDerniereCollecte(LocalDateTime derniereCollecte) {
        this.derniereCollecte = derniereCollecte;
    }
    
    public boolean isActif() {
        return actif;
    }
    
    public void setActif(boolean actif) {
        this.actif = actif;
    }
    
} 