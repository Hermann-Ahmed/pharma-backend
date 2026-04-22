package com.pharmacie.controller;

import com.pharmacie.service.VenteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Contrôleur REST pour les ventes.
 * 
 * GET    /api/ventes        → liste toutes les ventes
 * GET    /api/ventes/{id}   → détails d'une vente
 * POST   /api/ventes        → crée une vente
 * PATCH  /api/ventes/{id}/annuler → annule une vente
 */
@RestController
@RequestMapping("/api/ventes")
@RequiredArgsConstructor
public class VenteController {

    private final VenteService venteService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> findAll() {
        return ResponseEntity.ok(venteService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(venteService.findById(id));
    }

    /**
     * Crée une vente.
     * Authentication est injecté automatiquement par Spring Security
     * et permet de récupérer le nom de l'utilisateur connecté.
     * 
     * Body attendu :
     * {
     *   "nomClient": "M. Traoré",
     *   "avecOrdonnance": false,
     *   "lignes": [
     *     { "medicamentId": 1, "quantite": 2 },
     *     { "medicamentId": 3, "quantite": 1 }
     *   ]
     * }
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> creerVente(
            @RequestBody Map<String, Object> body,
            Authentication authentication) {

        String nomClient = (String) body.get("nomClient");
        Boolean avecOrdonnance = (Boolean) body.get("avecOrdonnance");

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> lignes = (List<Map<String, Object>>) body.get("lignes");

        // Récupère le nom de l'utilisateur connecté depuis le token JWT
        String nomVendeur = authentication != null ? authentication.getName() : "Inconnu";

        Map<String, Object> vente = venteService.creerVente(
            nomClient, avecOrdonnance, lignes, nomVendeur);

        return ResponseEntity.status(HttpStatus.CREATED).body(vente);
    }

    /** Annule une vente (admin uniquement) */
    @PatchMapping("/{id}/annuler")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> annulerVente(@PathVariable Long id) {
        return ResponseEntity.ok(venteService.annulerVente(id));
    }
}
