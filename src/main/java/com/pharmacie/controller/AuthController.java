package com.pharmacie.controller;

import com.pharmacie.entity.Utilisateur;
import com.pharmacie.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Contrôleur d'authentification.
 * Ces routes sont PUBLIQUES (pas besoin de token JWT) - configuré dans SecurityConfig.
 * 
 * POST /api/auth/login    → connexion
 * POST /api/auth/register → inscription
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Connexion : reçoit email + mot de passe, retourne un token JWT.
     * 
     * Body attendu :
     * {
     *   "email": "admin@pharmacie.com",
     *   "motDePasse": "password123"
     * }
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String motDePasse = body.get("motDePasse");

        if (email == null || motDePasse == null) {
            return ResponseEntity.badRequest().build();
        }

        Map<String, Object> response = authService.login(email, motDePasse);
        return ResponseEntity.ok(response);
    }

    /**
     * Inscription : crée un nouvel utilisateur.
     * 
     * Body attendu :
     * {
     *   "nom": "Dupont",
     *   "prenom": "Jean",
     *   "email": "jean@pharmacie.com",
     *   "motDePasse": "password123",
     *   "role": "PHARMACIEN"   (optionnel, défaut = CAISSIER)
     * }
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, String> body) {
        String nom = body.get("nom");
        String prenom = body.get("prenom");
        String email = body.get("email");
        String motDePasse = body.get("motDePasse");
        String roleStr = body.get("role");

        Utilisateur.Role role = null;
        if (roleStr != null) {
            try {
                role = Utilisateur.Role.valueOf(roleStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().build();
            }
        }

        Map<String, Object> response = authService.register(nom, prenom, email, motDePasse, role);
        return ResponseEntity.ok(response);
    }
}
