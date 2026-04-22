package com.pharmacie.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant une vente (transaction) réalisée en pharmacie.
 * Une vente peut contenir plusieurs lignes (LigneVente).
 */
@Entity
@Table(name = "ventes")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Vente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Nom du client ou "Anonyme" si non renseigné */
    private String nomClient;

    /** Montant total calculé de la vente */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal montantTotal;

    /** Statut : EN_COURS, FINALISEE, ANNULEE */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutVente statut;

    /** Indique si une ordonnance a été présentée */
    private Boolean avecOrdonnance = false;

    /** Nom du pharmacien/vendeur qui a réalisé la vente */
    private String nomVendeur;

    /** Date et heure de la vente */
    @Column(updatable = false)
    private LocalDateTime dateVente;

    /**
     * Relation One-To-Many : une vente a plusieurs lignes de vente.
     * cascade = ALL : toutes les opérations sur Vente se propagent aux LigneVente.
     * orphanRemoval = true : si une ligne est retirée de la liste, elle est supprimée en base.
     */
    @OneToMany(mappedBy = "vente", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<LigneVente> lignes = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        dateVente = LocalDateTime.now();
        if (statut == null) statut = StatutVente.EN_COURS;
    }

    /** Enum des statuts possibles d'une vente */
    public enum StatutVente {
        EN_COURS,    // Vente en cours de saisie
        FINALISEE,   // Vente terminée, stock débité
        ANNULEE      // Vente annulée, stock non débité
    }
}
