package com.pharmacie.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant une ordonnance médicale.
 * Une ordonnance est liée à un client et à un médecin prescripteur.
 * Elle peut être associée à une ou plusieurs ventes.
 */
@Entity
@Table(name = "ordonnances")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Ordonnance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Relation Many-To-One : plusieurs ordonnances peuvent appartenir à un client.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    /** Nom du médecin prescripteur */
    @Column(nullable = false)
    private String nomMedecin;

    /** Spécialité du médecin */
    private String specialiteMedecin;

    /** Date à laquelle l'ordonnance a été émise */
    @Column(nullable = false)
    private LocalDate dateEmission;

    /** Date d'expiration de l'ordonnance (souvent 3 mois après émission) */
    private LocalDate dateExpiration;

    /** Numéro de référence de l'ordonnance (pour traçabilité) */
    @Column(unique = true)
    private String numeroReference;

    /** Statut de l'ordonnance */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutOrdonnance statut;

    /** Notes ou observations du pharmacien */
    @Column(columnDefinition = "TEXT")
    private String notes;

    /**
     * Médicaments prescrits dans cette ordonnance.
     * Relation Many-To-Many avec Medicament via une table de jointure.
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "ordonnance_medicaments",
            joinColumns = @JoinColumn(name = "ordonnance_id"),
            inverseJoinColumns = @JoinColumn(name = "medicament_id")
    )
    @Builder.Default
    private List<Medicament> medicaments = new ArrayList<>();

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (statut == null) statut = StatutOrdonnance.EN_ATTENTE;
    }

    public enum StatutOrdonnance {
        EN_ATTENTE,   // Ordonnance reçue, pas encore délivrée
        DELIVREE,     // Médicaments délivrés
        PARTIELLEMENT_DELIVREE, // Certains médicaments manquants
        EXPIREE,      // Ordonnance périmée
        ANNULEE       // Annulée
    }
}