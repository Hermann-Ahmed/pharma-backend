package com.pharmacie.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant une commande passée à un fournisseur.
 * Cycle de vie : BROUILLON → ENVOYEE → RECUE (partiellement ou totalement) → ANNULEE
 *
 * Quand la commande passe en RECUE, le stock des médicaments concernés est automatiquement
 * réapprovisionné et un MouvementStock de type ENTREE est créé.
 */
@Entity
@Table(name = "commandes_fournisseur")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommandeFournisseur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Numéro de bon de commande (généré automatiquement) */
    @Column(unique = true, nullable = false)
    private String numeroBon;

    /** Fournisseur concerné */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fournisseur_id", nullable = false)
    private Fournisseur fournisseur;

    /** Statut de la commande */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutCommande statut;

    /** Date à laquelle la commande a été envoyée au fournisseur */
    private LocalDate dateCommande;

    /** Date de livraison prévue */
    private LocalDate dateLivraisonPrevue;

    /** Date de réception effective */
    private LocalDate dateLivraisonReelle;

    /** Montant total de la commande */
    @Column(precision = 10, scale = 2)
    private BigDecimal montantTotal;

    /** Notes / observations */
    @Column(columnDefinition = "TEXT")
    private String notes;

    /** Utilisateur qui a créé la commande */
    private String creePar;

    /**
     * Lignes de la commande : un médicament + quantité commandée + quantité reçue.
     */
    @OneToMany(mappedBy = "commande", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<LigneCommande> lignes = new ArrayList<>();

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (statut == null) statut = StatutCommande.BROUILLON;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum StatutCommande {
        BROUILLON,              // En cours de saisie
        ENVOYEE,                // Envoyée au fournisseur
        RECUE_PARTIELLEMENT,    // Livraison partielle
        RECUE,                  // Livraison complète, stock mis à jour
        ANNULEE                 // Annulée
    }
}