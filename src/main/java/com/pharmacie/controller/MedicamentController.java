package com.pharmacie.controller;

import com.pharmacie.dto.MedicamentRequest;
import com.pharmacie.dto.MedicamentResponse;
import com.pharmacie.service.MedicamentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Contrôleur REST pour les médicaments.
 * @RestController = @Controller + @ResponseBody (retourne du JSON automatiquement)
 * @RequestMapping définit le préfixe de toutes les routes de ce contrôleur.
 * 
 * Routes disponibles :
 * GET    /api/medicaments          → liste tous les médicaments
 * GET    /api/medicaments/{id}     → récupère un médicament
 * GET    /api/medicaments/search   → recherche par nom
 * GET    /api/medicaments/alertes  → médicaments en alerte stock
 * POST   /api/medicaments          → crée un médicament
 * PUT    /api/medicaments/{id}     → modifie un médicament
 * PATCH  /api/medicaments/{id}/stock → ajuste le stock
 * DELETE /api/medicaments/{id}     → supprime un médicament
 */
@RestController
@RequestMapping("/api/medicaments")
@RequiredArgsConstructor
public class MedicamentController {

    private final MedicamentService medicamentService;

    /** Récupère tous les médicaments (tous rôles autorisés) */
    @GetMapping
    public ResponseEntity<List<MedicamentResponse>> findAll() {
        return ResponseEntity.ok(medicamentService.findAll());
    }

    /** Récupère un médicament par son ID */
    @GetMapping("/{id}")
    public ResponseEntity<MedicamentResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(medicamentService.findById(id));
    }

    /** Recherche par nom (query param : /api/medicaments/search?nom=para) */
    @GetMapping("/search")
    public ResponseEntity<List<MedicamentResponse>> search(@RequestParam String nom) {
        return ResponseEntity.ok(medicamentService.searchByNom(nom));
    }

    /** Médicaments dont le stock est en alerte */
    @GetMapping("/alertes")
    public ResponseEntity<List<MedicamentResponse>> findEnAlerte() {
        return ResponseEntity.ok(medicamentService.findMedicamentsEnAlerte());
    }

    /**
     * Crée un médicament.
     * @Valid déclenche la validation des annotations (@NotBlank, @Min, etc.) de MedicamentRequest.
     * @PreAuthorize restreint l'accès aux ADMIN et PHARMACIEN.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIEN')")
    public ResponseEntity<MedicamentResponse> create(
            @Valid @RequestBody MedicamentRequest request) {
        MedicamentResponse created = medicamentService.create(request);
        // HTTP 201 Created = ressource créée avec succès
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /** Modifie un médicament existant */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIEN')")
    public ResponseEntity<MedicamentResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody MedicamentRequest request) {
        return ResponseEntity.ok(medicamentService.update(id, request));
    }

    /**
     * Ajuste le stock d'un médicament.
     * Body : { "quantite": 10 } pour ajouter, { "quantite": -5 } pour retirer.
     */
    @PatchMapping("/{id}/stock")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIEN')")
    public ResponseEntity<MedicamentResponse> ajusterStock(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> body) {
        Integer quantite = body.get("quantite");
        if (quantite == null) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(medicamentService.ajusterStock(id, quantite));
    }

    /** Supprime un médicament (admin uniquement) */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        medicamentService.delete(id);
        // HTTP 204 No Content = suppression réussie, pas de corps dans la réponse
        return ResponseEntity.noContent().build();
    }
}
