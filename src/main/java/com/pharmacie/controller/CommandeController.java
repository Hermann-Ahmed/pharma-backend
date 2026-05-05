package com.pharmacie.controller;

import com.pharmacie.service.FournisseurService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// ===================== COMMANDE CONTROLLER =====================
@RestController
@RequestMapping("/api/commandes")
@RequiredArgsConstructor
class CommandeController {

    private final FournisseurService fournisseurService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> findAll() {
        return ResponseEntity.ok(fournisseurService.findAllCommandes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(fournisseurService.findCommandeById(id));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(
            @RequestBody Map<String, Object> body, Authentication auth) {
        String creePar = auth != null ? auth.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(fournisseurService.createCommande(body, creePar));
    }

    /**
     * Change le statut d'une commande.
     * Body : { "statut": "ENVOYEE" }
     * ou pour réception partielle :
     * { "statut": "RECUE_PARTIELLEMENT", "quantitesRecues": { "1": 30, "2": 50 } }
     */
    @PatchMapping("/{id}/statut")
    public ResponseEntity<Map<String, Object>> changerStatut(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body,
            Authentication auth) {
        String statut = (String) body.get("statut");
        String creePar = auth != null ? auth.getName() : "system";
        return ResponseEntity.ok(
                fournisseurService.changerStatut(id, statut, body, creePar));
    }
}
