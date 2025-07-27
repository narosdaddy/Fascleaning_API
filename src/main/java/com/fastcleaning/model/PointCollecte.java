package com.fastcleaning.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "points_collecte")
@Data
@NoArgsConstructor
@AllArgsConstructor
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
} 