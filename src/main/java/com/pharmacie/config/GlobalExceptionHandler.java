package com.pharmacie.config;

import org.springframework.http.*;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Gestionnaire global des exceptions.
 * Au lieu de laisser Spring retourner des erreurs 500 génériques,
 * on intercepte les exceptions et on retourne des messages clairs au frontend.
 * 
 * @RestControllerAdvice : intercepte les exceptions de TOUS les contrôleurs.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Gère les erreurs de validation (@Valid).
     * Ex : champ obligatoire manquant, valeur hors limite, etc.
     * Retourne HTTP 400 avec la liste des champs invalides.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(
            MethodArgumentNotValidException ex) {

        // Collecte tous les messages d'erreur par champ
        Map<String, String> erreurs = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            erreurs.put(error.getField(), error.getDefaultMessage());
        }

        Map<String, Object> response = buildErrorResponse(
            HttpStatus.BAD_REQUEST,
            "Erreur de validation",
            erreurs.toString()
        );

        return ResponseEntity.badRequest().body(response);
    }

    /**
     * Gère nos exceptions métier (RuntimeException).
     * Ex : stock insuffisant, médicament introuvable, email déjà utilisé.
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(RuntimeException ex) {
        // Détermine le code HTTP approprié selon le message
        HttpStatus status = HttpStatus.BAD_REQUEST;
        if (ex.getMessage() != null && ex.getMessage().contains("non trouvé")) {
            status = HttpStatus.NOT_FOUND; // 404 pour les ressources introuvables
        }

        return ResponseEntity
            .status(status)
            .body(buildErrorResponse(status, "Erreur", ex.getMessage()));
    }

    /**
     * Gère toutes les autres exceptions inattendues.
     * Retourne HTTP 500 avec un message générique (on ne veut pas exposer les détails en prod).
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneralException(Exception ex) {
        ex.printStackTrace(); // Log l'erreur côté serveur

        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Erreur interne du serveur",
                "Une erreur inattendue s'est produite"
            ));
    }

    /** Construit une réponse d'erreur standardisée */
    private Map<String, Object> buildErrorResponse(HttpStatus status, String erreur, String message) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", status.value());
        response.put("erreur", erreur);
        response.put("message", message);
        return response;
    }
}
