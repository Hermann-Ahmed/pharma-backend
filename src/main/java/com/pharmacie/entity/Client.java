package com.pharmacie.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant un client de la pharmacie.
 * Un client peut avoir plusieurs ventes et plusieurs ordonnances associées.
 */
@Entity
@Table(name = "clients")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    @Column(nullable = false)
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    @Column(nullable = false)
    private String prenom;

    /** Numéro de téléphone (optionnel mais utile pour le suivi) */
    private String telephone;

    @Email(message = "Email invalide")
    private String email;

    /** Adresse complète */
    private String adresse;

    /** Date de naissance (utile pour certains traitements) */
    private LocalDate dateNaissance;

    /**
     * Allergies connues du client.
     * Stocké en texte libre pour le MVP.
     */
    @Column(columnDefinition = "TEXT")
    private String allergies;

    /** Notes du pharmacien sur ce client */
    @Column(columnDefinition = "TEXT")
    private String notes;

    /**
     * Relation One-To-Many : un client a plusieurs ordonnances.
     * mappedBy = le champ "client" dans l'entité Ordonnance.
     */
    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Ordonnance> ordonnances = new ArrayList<>();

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