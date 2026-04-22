package com.pharmacie.service;

import com.pharmacie.entity.Utilisateur;
import com.pharmacie.repository.UtilisateurRepository;
import com.pharmacie.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

/**
 * Service d'authentification : gère la connexion et l'inscription.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    /**
     * Connexion : vérifie email + mot de passe, retourne un token JWT.
     */
    public Map<String, Object> login(String email, String motDePasse) {
        // Spring Security vérifie les credentials (email + mot de passe hashé)
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(email, motDePasse)
        );

        // Met l'authentification dans le contexte Spring Security
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Génère le token JWT
        String token = jwtUtils.generateJwtToken(authentication);

        // Récupère l'utilisateur pour retourner ses infos avec le token
        Utilisateur utilisateur = utilisateurRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // Construit la réponse avec le token et les infos utilisateur
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("type", "Bearer");
        response.put("id", utilisateur.getId());
        response.put("nom", utilisateur.getNom());
        response.put("prenom", utilisateur.getPrenom());
        response.put("email", utilisateur.getEmail());
        response.put("role", utilisateur.getRole());

        return response;
    }

    /**
     * Inscription : crée un nouvel utilisateur avec mot de passe hashé.
     */
    public Map<String, Object> register(String nom, String prenom, String email,
                                         String motDePasse, Utilisateur.Role role) {
        // Vérifie que l'email n'est pas déjà utilisé
        if (utilisateurRepository.existsByEmail(email)) {
            throw new RuntimeException("Cet email est déjà utilisé : " + email);
        }

        // Crée l'utilisateur avec le mot de passe hashé (JAMAIS en clair !)
        Utilisateur utilisateur = Utilisateur.builder()
            .nom(nom)
            .prenom(prenom)
            .email(email)
            .motDePasse(passwordEncoder.encode(motDePasse))  // BCrypt hash
            .role(role != null ? role : Utilisateur.Role.CAISSIER)
            .actif(true)
            .build();

        utilisateurRepository.save(utilisateur);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Utilisateur créé avec succès");
        response.put("email", email);
        return response;
    }
}
