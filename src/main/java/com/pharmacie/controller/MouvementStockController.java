package com.pharmacie.controller;

import com.pharmacie.service.MouvementStockService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// ===================== MOUVEMENT STOCK CONTROLLER =====================
@RestController
@RequestMapping("/api/mouvements-stock")
@RequiredArgsConstructor
class MouvementStockController {

    private final MouvementStockService mouvementStockService;

    /**
     * Tous les mouvements récents
     */
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> findRecents(
            @RequestParam(defaultValue = "50") int limit) {
        return ResponseEntity.ok(mouvementStockService.findRecents(limit));
    }

    /**
     * Historique d'un médicament
     */
    @GetMapping("/medicament/{medicamentId}")
    public ResponseEntity<List<Map<String, Object>>> findByMedicament(
            @PathVariable Long medicamentId) {
        return ResponseEntity.ok(mouvementStockService.findByMedicament(medicamentId));
    }
}
