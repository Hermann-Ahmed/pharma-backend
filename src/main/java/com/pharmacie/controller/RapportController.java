package com.pharmacie.controller;

import com.pharmacie.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;


// ===================== RAPPORT CONTROLLER =====================
@RestController
@RequestMapping("/api/rapports")
@RequiredArgsConstructor
class RapportController {

    private final RapportService rapportService;

    /** Statistiques enrichies pour le dashboard */
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        return ResponseEntity.ok(rapportService.getDashboardStats());
    }

    /** Données ventes par jour (paramètre : nb de jours) */
    @GetMapping("/ventes/par-jour")
    public ResponseEntity<List<Map<String, Object>>> getVentesParJour(
            @RequestParam(defaultValue = "30") int jours) {
        return ResponseEntity.ok(rapportService.getVentesParJour(jours));
    }

    /** Top médicaments vendus */
    @GetMapping("/ventes/top-medicaments")
    public ResponseEntity<List<Map<String, Object>>> getTopMedicaments(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(rapportService.getTopMedicamentsVendus(limit));
    }

    /** Rapport de stock complet */
    @GetMapping("/stock")
    public ResponseEntity<Map<String, Object>> getRapportStock() {
        return ResponseEntity.ok(rapportService.getRapportStock());
    }

    /** Rapport des ventes sur une période */
    @GetMapping("/ventes")
    public ResponseEntity<Map<String, Object>> getRapportVentes(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(rapportService.getRapportVentes(debut, fin));
    }
}