package com.pharmacie.controller;

import com.pharmacie.service.FournisseurService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// ===================== FOURNISSEUR CONTROLLER =====================
/**
 * GET    /api/fournisseurs          → liste
 * GET    /api/fournisseurs/{id}     → détails
 * POST   /api/fournisseurs          → créer
 * PUT    /api/fournisseurs/{id}     → modifier
 * GET    /api/commandes             → toutes les commandes
 * GET    /api/commandes/{id}        → détails
 * POST   /api/commandes             → créer une commande
 * PATCH  /api/commandes/{id}/statut → changer le statut (envoi / réception)
 */
@RestController
@RequestMapping("/api/fournisseurs")
@RequiredArgsConstructor
class FournisseurController {

    private final FournisseurService fournisseurService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> findAll() {
        return ResponseEntity.ok(fournisseurService.findAllFournisseurs());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(fournisseurService.findFournisseurById(id));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody Map<String, Object> body) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(fournisseurService.createFournisseur(body));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(fournisseurService.updateFournisseur(id, body));
    }
}
