package com.pharmacie.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

/**
 * Entité représentant une ligne dans une vente.
 * Par exemple : "3 x Paracétamol 500mg à 500 FCFA = 1500 FCFA"
 */
@Entity
@Table(name = "lignes_vente")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LigneVente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Relation Many-To-One : plusieurs lignes appartiennent à une vente.
     * @JoinColumn précise la colonne de clé étrangère dans la table lignes_vente.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vente_id", nullable = false)
    private Vente vente;

    /**
     * Relation Many-To-One vers le médicament vendu.
     * On garde aussi une copie du prix au moment de la vente (prixUnitaire)
     * car le prix peut changer après la vente.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "medicament_id", nullable = false)
    private Medicament medicament;

    /** Quantité vendue dans cette ligne */
    @Min(value = 1, message = "La quantité doit être au moins 1")
    @Column(nullable = false)
    private Integer quantite;

    /** Prix unitaire AU MOMENT de la vente (snapshot) */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prixUnitaire;

    /** Sous-total = quantite * prixUnitaire */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal sousTotal;
}
