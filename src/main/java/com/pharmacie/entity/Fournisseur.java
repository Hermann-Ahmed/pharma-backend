package com.pharmacie.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant un fournisseur de médicaments.
 * Un fournisseur peut livrer plusieurs commandes de réapprovisionnement.
 */
@Entity
@Table(name = "fournisseurs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Fournisseur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    @Column(nullable = false, unique = true)
    private String nom;

    /** Nom du contact principal chez ce fournisseur */
    private String nomContact;

    @Email(message = "Email invalide")
    private String email;

    private String telephone;
    private String adresse;
    private String ville;
    private String pays;

    /** Délai de livraison habituel en jours */
    private Integer delaiLivraisonJours;

    /** Notes internes sur ce fournisseur */
    @Column(columnDefinition = "TEXT")
    private String notes;

    /** Fournisseur actif ou archivé */
    @Column(nullable = false)
    private Boolean actif = true;

    /**
     * Relation One-To-Many : un fournisseur peut avoir plusieurs commandes.
     */
    @OneToMany(mappedBy = "fournisseur", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<CommandeFournisseur> commandes = new ArrayList<>();

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}