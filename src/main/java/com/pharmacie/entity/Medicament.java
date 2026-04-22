package com.pharmacie.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entité JPA représentant un médicament dans la base de données.
 * @Entity indique à JPA que cette classe correspond à une table en base.
 * @Table précise le nom de la table.
 * Lombok (@Data, @Builder, etc.) génère automatiquement les getters/setters/constructeurs.
 */
@Entity
@Table(name = "medicaments")
@Data                   // Génère getters, setters, toString, equals, hashCode
@Builder                // Permet la construction via builder pattern
@NoArgsConstructor      // Constructeur sans arguments (requis par JPA)
@AllArgsConstructor     // Constructeur avec tous les arguments
public class Medicament {

    /** Identifiant unique, auto-incrémenté par la base de données */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Nom du médicament - obligatoire, max 200 caractères */
    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 200)
    @Column(nullable = false)
    private String nom;

    /** Description / composition du médicament */
    @Column(columnDefinition = "TEXT")
    private String description;

    /** Catégorie : ANALGESIQUE, ANTIBIOTIQUE, ANTIFONGIQUE, etc. */
    @NotBlank(message = "La catégorie est obligatoire")
    @Column(nullable = false)
    private String categorie;

    /** Prix de vente unitaire - précision 10 chiffres, 2 décimales */
    @NotNull(message = "Le prix est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false)
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prix;

    /** Quantité disponible en stock */
    @Min(value = 0, message = "Le stock ne peut pas être négatif")
    @Column(nullable = false)
    private Integer stockQuantite;

    /** Seuil minimum de stock - alerte quand stockQuantite <= seuilAlerte */
    @Column(nullable = false)
    private Integer seuilAlerte;

    /** Date d'expiration du lot */
    private LocalDate dateExpiration;

    /** Numéro de lot du fournisseur */
    private String numeroLot;

    /** Fabricant / fournisseur */
    private String fabricant;

    /** Ordonnance requise ou non */
    @Column(nullable = false)
    private Boolean ordonnanceRequise = false;

    /** Date de création de l'enregistrement - remplie automatiquement */
    @Column(updatable = false)
    private LocalDateTime createdAt;

    /** Date de dernière modification */
    private LocalDateTime updatedAt;

    /**
     * Méthode appelée automatiquement avant la première insertion en base.
     * Permet de remplir les champs de date automatiquement.
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    /**
     * Méthode appelée automatiquement avant chaque mise à jour en base.
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
