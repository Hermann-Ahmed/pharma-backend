package com.pharmacie.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

// ---- Réponse pour une ligne de vente ----
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class LigneVenteResponse {
    private Long id;
    private Long medicamentId;
    private String medicamentNom;
    private Integer quantite;
    private BigDecimal prixUnitaire;
    private BigDecimal sousTotal;
}
