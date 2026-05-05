package com.pharmacie.service;

import com.pharmacie.entity.Medicament;
import com.pharmacie.entity.MouvementStock;
import com.pharmacie.repository.MouvementStockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service gérant l'historique des mouvements de stock.
 * Ce service est appelé par VenteService, CommandeService et MedicamentService
 * à chaque fois que le stock d'un médicament change.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class MouvementStockService {

    private final MouvementStockRepository mouvementStockRepository;

    /**
     * Enregistre un mouvement de stock.
     * Méthode centrale appelée par tous les autres services.
     *
     * @param medicament   Le médicament concerné
     * @param type         Type de mouvement (ENTREE, SORTIE, etc.)
     * @param quantite     Quantité (toujours positive)
     * @param stockAvant   Stock avant le mouvement
     * @param motif        Description du mouvement
     * @param referenceId  ID de l'entité source (vente, commande...)
     * @param referenceType Type de la référence ("VENTE", "COMMANDE"...)
     * @param creePar      Email de l'utilisateur connecté
     */
    public MouvementStock enregistrer(Medicament medicament,
                                      MouvementStock.TypeMouvement type,
                                      int quantite,
                                      int stockAvant,
                                      String motif,
                                      Long referenceId,
                                      String referenceType,
                                      String creePar) {
        MouvementStock mouvement = MouvementStock.builder()
                .medicament(medicament)
                .type(type)
                .quantite(quantite)
                .stockAvant(stockAvant)
                .stockApres(medicament.getStockQuantite()) // Stock après la modification
                .motif(motif)
                .referenceId(referenceId)
                .referenceType(referenceType)
                .creePar(creePar)
                .build();

        return mouvementStockRepository.save(mouvement);
    }

    /**
     * Historique complet des mouvements d'un médicament donné.
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> findByMedicament(Long medicamentId) {
        return mouvementStockRepository
                .findByMedicamentIdOrderByCreatedAtDesc(medicamentId)
                .stream().map(this::toMap).collect(Collectors.toList());
    }

    /**
     * Tous les mouvements dans une période (pour les rapports).
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> findByPeriode(LocalDateTime debut, LocalDateTime fin) {
        return mouvementStockRepository
                .findByCreatedAtBetweenOrderByCreatedAtDesc(debut, fin)
                .stream().map(this::toMap).collect(Collectors.toList());
    }

    /**
     * Les 20 derniers mouvements (pour le dashboard).
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> findRecents(int limit) {
        return mouvementStockRepository
                .findLastMovements(PageRequest.of(0, limit))
                .stream().map(this::toMap).collect(Collectors.toList());
    }

    /**
     * Statistiques des mouvements sur une période :
     * nombre d'entrées, sorties, quantités totales.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getStatsPeriode(LocalDateTime debut, LocalDateTime fin) {
        List<Object[]> rows = mouvementStockRepository.getStatsByPeriode(debut, fin);
        Map<String, Object> stats = new HashMap<>();
        long totalEntrees = 0, totalSorties = 0;
        long qteEntrees = 0, qteSorties = 0;

        for (Object[] row : rows) {
            MouvementStock.TypeMouvement type = (MouvementStock.TypeMouvement) row[0];
            long count = ((Number) row[1]).longValue();
            long qte = row[2] != null ? ((Number) row[2]).longValue() : 0;

            if (type == MouvementStock.TypeMouvement.ENTREE ||
                    type == MouvementStock.TypeMouvement.AJUSTEMENT_POSITIF ||
                    type == MouvementStock.TypeMouvement.RETOUR_CLIENT) {
                totalEntrees += count;
                qteEntrees += qte;
            } else {
                totalSorties += count;
                qteSorties += qte;
            }
        }

        stats.put("totalEntrees", totalEntrees);
        stats.put("totalSorties", totalSorties);
        stats.put("quantiteEntrees", qteEntrees);
        stats.put("quantiteSorties", qteSorties);
        return stats;
    }

    private Map<String, Object> toMap(MouvementStock m) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", m.getId());
        map.put("medicamentId", m.getMedicament().getId());
        map.put("medicamentNom", m.getMedicament().getNom());
        map.put("type", m.getType());
        map.put("quantite", m.getQuantite());
        map.put("stockAvant", m.getStockAvant());
        map.put("stockApres", m.getStockApres());
        map.put("motif", m.getMotif());
        map.put("referenceId", m.getReferenceId());
        map.put("referenceType", m.getReferenceType());
        map.put("creePar", m.getCreePar());
        map.put("createdAt", m.getCreatedAt());
        return map;
    }
}