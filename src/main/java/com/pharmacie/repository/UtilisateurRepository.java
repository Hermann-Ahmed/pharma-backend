package com.pharmacie.repository;

import com.pharmacie.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Repository pour les utilisateurs.
 * Optional<Utilisateur> signifie que le résultat peut être absent (évite les NullPointerException).
 */
@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    /** Recherche un utilisateur par email (utilisé lors de la connexion) */
    Optional<Utilisateur> findByEmail(String email);

    /** Vérifie si un email est déjà utilisé (lors de l'inscription) */
    boolean existsByEmail(String email);
}
