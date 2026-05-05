package com.pharmacie.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Entité traçant chaque mouvement de stock (entrée ou sortie).
 * Chaque fois que le stock d'un médicament change, on crée un MouvementStock.
 *
 * Sources possibles d'un mouvement :
 * - VENTE : sortie via une vente
 * - COMMANDE : entrée via la réception d'une commande fournisseur
 * - AJUSTEMENT_MANUEL : correction manuelle par un pharmacien
 * - RETOUR : retour d'un client ou retour fournisseur
 * - PEREMPTION : retrait de stock expiré
 */
@Entity
@Table(name = "mouvements_stock")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MouvementStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Médicament concerné par ce mouvement */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "medicament_id", nullable = false)
    private Medicament medicament;

    /** Type de mouvement */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeMouvement type;

    /**
     * Quantité du mouvement.
     * TOUJOURS POSITIVE ici — le type (ENTREE/SORTIE) détermine le sens.
     */
    @Column(nullable = false)
    private Integer quantite;

    /** Stock avant le mouvement (pour l'audit) */
    @Column(nullable = false)
    private Integer stockAvant;

    /** Stock après le mouvement */
    @Column(nullable = false)
    private Integer stockApres;

    /** Motif ou description du mouvement */
    private String motif;

    /** Référence à l'entité source (ex: ID de la vente, ID de la commande) */
    private Long referenceId;

    /** Type de la référence ("VENTE", "COMMANDE", etc.) */
    private String referenceType;

    /** Utilisateur qui a déclenché le mouvement */
    private String creePar;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum TypeMouvement {
        ENTREE,             // Stock augmente
        SORTIE,             // Stock diminue
        AJUSTEMENT_POSITIF, // Correction à la hausse
        AJUSTEMENT_NEGATIF, // Correction à la baisse
        RETOUR_CLIENT,      // Retour d'un client
        PEREMPTION          // Retrait de médicaments périmés
    }
}