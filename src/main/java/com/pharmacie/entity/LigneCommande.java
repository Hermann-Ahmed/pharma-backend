package com.pharmacie.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

/**
 * Ligne d'une commande fournisseur : un médicament commandé.
 * On distingue quantitéCommandée et quantitéReçue pour les livraisons partielles.
 */
@Entity
@Table(name = "lignes_commande")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LigneCommande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commande_id", nullable = false)
    private CommandeFournisseur commande;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "medicament_id", nullable = false)
    private Medicament medicament;

    /** Quantité commandée au fournisseur */
    @Column(nullable = false)
    private Integer quantiteCommandee;

    /** Quantité effectivement reçue (peut être inférieure si livraison partielle) */
    private Integer quantiteRecue = 0;

    /** Prix unitaire d'achat fournisseur */
    @Column(precision = 10, scale = 2)
    private BigDecimal prixUnitaireAchat;

    /** Sous-total = quantiteCommandee * prixUnitaireAchat */
    @Column(precision = 10, scale = 2)
    private BigDecimal sousTotal;
}