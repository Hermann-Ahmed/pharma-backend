package com.pharmacie.controller;

import com.pharmacie.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


// ===================== CLIENT CONTROLLER =====================

/**
 * GET    /api/clients              → liste tous les clients
 * GET    /api/clients/{id}         → détails d'un client
 * GET    /api/clients/search?q=    → recherche
 * POST   /api/clients              → créer
 * PUT    /api/clients/{id}         → modifier
 * DELETE /api/clients/{id}         → supprimer
 * GET    /api/clients/{id}/ordonnances → ordonnances du client
 * POST   /api/clients/{id}/ordonnances → créer une ordonnance
 * PATCH  /api/ordonnances/{id}/statut  → changer statut ordonnance
 */
@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
class ClientController {

    private final ClientService clientService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> findAll() {
        return ResponseEntity.ok(clientService.findAllClients());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(clientService.findClientById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Map<String, Object>>> search(@RequestParam String q) {
        return ResponseEntity.ok(clientService.searchClients(q));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody Map<String, Object> body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clientService.createClient(body));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(clientService.updateClient(id, body));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        clientService.deleteClient(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/ordonnances")
    public ResponseEntity<List<Map<String, Object>>> getOrdonnances(@PathVariable Long id) {
        return ResponseEntity.ok(clientService.findOrdonnancesByClient(id));
    }

    @PostMapping("/{id}/ordonnances")
    public ResponseEntity<Map<String, Object>> createOrdonnance(
            @PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(clientService.createOrdonnance(id, body));
    }
}
