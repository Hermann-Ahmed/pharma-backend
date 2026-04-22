package com.pharmacie.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTOs pour la création et la consultation des ventes.
 */

// ---- Requête pour créer une vente ----
@Data
@NoArgsConstructor
@AllArgsConstructor
class VenteRequest {
    private String nomClient;
    private Boolean avecOrdonnance = false;

    /**
     * Liste des lignes de la vente
     */
    @NotEmpty(message = "La vente doit contenir au moins un médicament")
    private List<LigneVenteRequest> lignes;
}
