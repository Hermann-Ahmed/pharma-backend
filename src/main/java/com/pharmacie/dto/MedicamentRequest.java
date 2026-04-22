package com.pharmacie.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO = Data Transfer Object.
 * On utilise des DTOs pour séparer ce qu'on reçoit/envoie de l'API
 * de ce qu'on stocke en base. Cela évite d'exposer des champs sensibles.
 */

// ---- Requête : données reçues pour créer/modifier un médicament ----
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicamentRequest {

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    private String description;

    @NotBlank(message = "La catégorie est obligatoire")
    private String categorie;

    @NotNull(message = "Le prix est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le prix doit être positif")
    private BigDecimal prix;

    @NotNull(message = "La quantité en stock est obligatoire")
    @Min(value = 0, message = "Le stock ne peut pas être négatif")
    private Integer stockQuantite;

    @NotNull(message = "Le seuil d'alerte est obligatoire")
    @Min(value = 0)
    private Integer seuilAlerte;

    private LocalDate dateExpiration;
    private String numeroLot;
    private String fabricant;
    private Boolean ordonnanceRequise = false;
}
