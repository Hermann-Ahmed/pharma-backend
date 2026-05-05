package com.pharmacie.controller;

import com.pharmacie.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// ===================== ORDONNANCE CONTROLLER =====================
@RestController
@RequestMapping("/api/ordonnances")
@RequiredArgsConstructor
class OrdonnanceController {

    private final ClientService clientService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> findAll() {
        return ResponseEntity.ok(clientService.findAllOrdonnances());
    }

    @PatchMapping("/{id}/statut")
    public ResponseEntity<Map<String, Object>> updateStatut(
            @PathVariable Long id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(
                clientService.updateStatutOrdonnance(id, body.get("statut")));
    }
}
