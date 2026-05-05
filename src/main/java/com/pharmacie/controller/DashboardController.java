package com.pharmacie.controller;

import com.pharmacie.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.Map;

/**
 * Contrôleur pour les statistiques du tableau de bord.
 * GET /api/dashboard/statistiques
 */
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/statistiques")
    public ResponseEntity<Map<String, Object>> getStatistiques() {
        return ResponseEntity.ok(dashboardService.getStatistiques());
    }

    /** Route de santé pour vérifier que l'API fonctionne */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "message", "API Pharmacie opérationnelle"
        ));
    }
}
