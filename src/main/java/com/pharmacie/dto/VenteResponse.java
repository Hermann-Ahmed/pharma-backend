package com.pharmacie.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// ---- Réponse pour une vente ----
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class VenteResponse {
    private Long id;
    private String nomClient;
    private BigDecimal montantTotal;
    private String statut;
    private Boolean avecOrdonnance;
    private String nomVendeur;
    private LocalDateTime dateVente;
    private List<LigneVenteResponse> lignes;
}

