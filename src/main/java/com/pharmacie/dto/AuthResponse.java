package com.pharmacie.dto;

import com.pharmacie.entity.Utilisateur;
import lombok.*;

// ---- Réponse d'authentification (retourne le token JWT) ----
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class AuthResponse {
    /** Le token JWT à inclure dans chaque requête suivante (header Authorization: Bearer {token}) */
    private String token;
    private String type = "Bearer";
    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private Utilisateur.Role role;
}