package com.pharmacie.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Entité représentant un utilisateur du système (pharmacien, caissier, admin).
 * Utilisée pour l'authentification avec Spring Security.
 */
@Entity
@Table(name = "utilisateurs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String nom;

    @NotBlank
    @Column(nullable = false)
    private String prenom;

    /** L'email sert de nom d'utilisateur pour se connecter */
    @NotBlank
    @Email
    @Column(nullable = false, unique = true)
    private String email;

    /** Mot de passe haché (BCrypt) - ne jamais stocker en clair ! */
    @Column(nullable = false)
    private String motDePasse;

    /**
     * Rôle de l'utilisateur dans le système.
     * ADMIN : accès complet
     * PHARMACIEN : gestion médicaments + ventes
     * CAISSIER : ventes uniquement
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    /** Compte actif ou désactivé */
    @Column(nullable = false)
    private Boolean actif = true;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    /** Enum des rôles disponibles */
    public enum Role {
        ADMIN,
        PHARMACIEN,
        CAISSIER
    }
}
