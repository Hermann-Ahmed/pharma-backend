package com.pharmacie.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO de réponse : données renvoyées par l'API au frontend.
 * Contient un champ supplémentaire "enAlerte" calculé à la volée.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicamentResponse {

    private Long id;
    private String nom;
    private String description;
    private String categorie;
    private BigDecimal prix;
    private Integer stockQuantite;
    private Integer seuilAlerte;
    private LocalDate dateExpiration;
    private String numeroLot;
    private String fabricant;
    private Boolean ordonnanceRequise;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Champ calculé : true si le stock est inférieur ou égal au seuil d'alerte.
     * Ce champ n'est pas stocké en base, il est calculé lors de la réponse.
     */
    private Boolean enAlerte;

    /**
     * Champ calculé : true si le médicament expire dans moins de 30 jours.
     */
    private Boolean bientotPerime;
}
