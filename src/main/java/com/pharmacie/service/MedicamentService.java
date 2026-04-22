package com.pharmacie.service;

import com.pharmacie.dto.MedicamentRequest;
import com.pharmacie.dto.MedicamentResponse;
import com.pharmacie.entity.Medicament;
import com.pharmacie.repository.MedicamentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service métier pour la gestion des médicaments.
 * Le service contient la logique métier (règles business).
 * Le contrôleur reçoit la requête HTTP → appelle le service → le service appelle le repository.
 * 
 * @Service : Spring crée une instance unique (singleton) de ce service.
 * @Transactional : Les méthodes s'exécutent dans une transaction BD (rollback automatique si erreur).
 */
@Service
@RequiredArgsConstructor
@Transactional
public class MedicamentService {

    private final MedicamentRepository medicamentRepository;

    /**
     * Récupère tous les médicaments.
     * @ReadOnly optimise les requêtes en lecture seule.
     */
    @Transactional(readOnly = true)
    public List<MedicamentResponse> findAll() {
        return medicamentRepository.findAll()
            .stream()
            .map(this::toResponse)  // Convertit chaque Medicament en MedicamentResponse
            .collect(Collectors.toList());
    }

    /**
     * Récupère un médicament par son ID.
     * orElseThrow lance une exception si l'ID n'existe pas.
     */
    @Transactional(readOnly = true)
    public MedicamentResponse findById(Long id) {
        Medicament medicament = medicamentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Médicament non trouvé avec l'id : " + id));
        return toResponse(medicament);
    }

    /**
     * Recherche des médicaments par nom.
     */
    @Transactional(readOnly = true)
    public List<MedicamentResponse> searchByNom(String nom) {
        return medicamentRepository.findByNomContainingIgnoreCase(nom)
            .stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    /**
     * Crée un nouveau médicament.
     * Vérifie d'abord qu'aucun médicament avec le même nom n'existe déjà.
     */
    public MedicamentResponse create(MedicamentRequest request) {
        // Règle métier : pas de doublons par nom
        if (medicamentRepository.existsByNomIgnoreCase(request.getNom())) {
            throw new RuntimeException("Un médicament avec ce nom existe déjà : " + request.getNom());
        }

        // Convertit le DTO en entité et sauvegarde
        Medicament medicament = toEntity(request);
        Medicament saved = medicamentRepository.save(medicament);
        return toResponse(saved);
    }

    /**
     * Met à jour un médicament existant.
     */
    public MedicamentResponse update(Long id, MedicamentRequest request) {
        // Vérifie que le médicament existe
        Medicament medicament = medicamentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Médicament non trouvé avec l'id : " + id));

        // Met à jour les champs
        medicament.setNom(request.getNom());
        medicament.setDescription(request.getDescription());
        medicament.setCategorie(request.getCategorie());
        medicament.setPrix(request.getPrix());
        medicament.setStockQuantite(request.getStockQuantite());
        medicament.setSeuilAlerte(request.getSeuilAlerte());
        medicament.setDateExpiration(request.getDateExpiration());
        medicament.setNumeroLot(request.getNumeroLot());
        medicament.setFabricant(request.getFabricant());
        medicament.setOrdonnanceRequise(request.getOrdonnanceRequise());

        // save() fait un UPDATE car l'entité a déjà un ID
        Medicament updated = medicamentRepository.save(medicament);
        return toResponse(updated);
    }

    /**
     * Ajuste le stock d'un médicament (ajout ou retrait).
     * quantite peut être négative pour retirer du stock.
     */
    public MedicamentResponse ajusterStock(Long id, int quantite) {
        Medicament medicament = medicamentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Médicament non trouvé avec l'id : " + id));

        int nouveauStock = medicament.getStockQuantite() + quantite;

        // Règle métier : le stock ne peut pas devenir négatif
        if (nouveauStock < 0) {
            throw new RuntimeException(
                "Stock insuffisant. Stock actuel : " + medicament.getStockQuantite() +
                ", quantité demandée : " + Math.abs(quantite));
        }

        medicament.setStockQuantite(nouveauStock);
        return toResponse(medicamentRepository.save(medicament));
    }

    /**
     * Supprime un médicament.
     */
    public void delete(Long id) {
        if (!medicamentRepository.existsById(id)) {
            throw new RuntimeException("Médicament non trouvé avec l'id : " + id);
        }
        medicamentRepository.deleteById(id);
    }

    /**
     * Retourne les médicaments dont le stock est en alerte.
     */
    @Transactional(readOnly = true)
    public List<MedicamentResponse> findMedicamentsEnAlerte() {
        return medicamentRepository.findMedicamentsEnAlerte()
            .stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    // ---- Méthodes de conversion (DTO <-> Entité) ----

    /**
     * Convertit un MedicamentRequest (DTO reçu) en entité Medicament.
     */
    private Medicament toEntity(MedicamentRequest request) {
        return Medicament.builder()
            .nom(request.getNom())
            .description(request.getDescription())
            .categorie(request.getCategorie())
            .prix(request.getPrix())
            .stockQuantite(request.getStockQuantite())
            .seuilAlerte(request.getSeuilAlerte())
            .dateExpiration(request.getDateExpiration())
            .numeroLot(request.getNumeroLot())
            .fabricant(request.getFabricant())
            .ordonnanceRequise(request.getOrdonnanceRequise() != null
                ? request.getOrdonnanceRequise() : false)
            .build();
    }

    /**
     * Convertit une entité Medicament en MedicamentResponse (DTO à envoyer).
     * Calcule aussi les champs dérivés (enAlerte, bientotPerime).
     */
    private MedicamentResponse toResponse(Medicament m) {
        // Vérifie si le médicament expire dans moins de 30 jours
        boolean bientotPerime = m.getDateExpiration() != null &&
            m.getDateExpiration().isBefore(LocalDate.now().plusDays(30));

        return MedicamentResponse.builder()
            .id(m.getId())
            .nom(m.getNom())
            .description(m.getDescription())
            .categorie(m.getCategorie())
            .prix(m.getPrix())
            .stockQuantite(m.getStockQuantite())
            .seuilAlerte(m.getSeuilAlerte())
            .dateExpiration(m.getDateExpiration())
            .numeroLot(m.getNumeroLot())
            .fabricant(m.getFabricant())
            .ordonnanceRequise(m.getOrdonnanceRequise())
            .createdAt(m.getCreatedAt())
            .updatedAt(m.getUpdatedAt())
            // Champs calculés
            .enAlerte(m.getStockQuantite() <= m.getSeuilAlerte())
            .bientotPerime(bientotPerime)
            .build();
    }
}
