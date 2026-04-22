package com.pharmacie.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// ---- Requête pour une ligne de vente ----
@Data
@NoArgsConstructor
@AllArgsConstructor
class LigneVenteRequest {
    @NotNull(message = "L'ID du médicament est obligatoire")
    private Long medicamentId;

    @NotNull
    @Min(value = 1, message = "La quantité doit être au moins 1")
    private Integer quantite;
}
