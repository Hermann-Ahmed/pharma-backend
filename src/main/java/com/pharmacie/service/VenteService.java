package com.pharmacie.service;

import com.pharmacie.entity.*;
import com.pharmacie.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service métier pour la gestion des ventes.
 * La logique principale : lors d'une vente finalisée, on débite le stock de chaque médicament.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class VenteService {

    private final VenteRepository venteRepository;
    private final MedicamentRepository medicamentRepository;

    /**
     * Crée et finalise une vente :
     * 1. Vérifie le stock disponible pour chaque médicament
     * 2. Calcule les sous-totaux et le total
     * 3. Débite le stock
     * 4. Sauvegarde la vente
     */
    public Map<String, Object> creerVente(String nomClient, Boolean avecOrdonnance,
                                           List<Map<String, Object>> lignesData,
                                           String nomVendeur) {
        Vente vente = new Vente();
        vente.setNomClient(nomClient != null ? nomClient : "Anonyme");
        vente.setAvecOrdonnance(avecOrdonnance != null ? avecOrdonnance : false);
        vente.setNomVendeur(nomVendeur);
        vente.setStatut(Vente.StatutVente.EN_COURS);
        vente.setLignes(new ArrayList<>());

        BigDecimal montantTotal = BigDecimal.ZERO;

        // Traite chaque ligne de la vente
        for (Map<String, Object> ligneData : lignesData) {
            Long medicamentId = Long.valueOf(ligneData.get("medicamentId").toString());
            int quantite = Integer.parseInt(ligneData.get("quantite").toString());

            // Récupère le médicament
            Medicament medicament = medicamentRepository.findById(medicamentId)
                .orElseThrow(() -> new RuntimeException(
                    "Médicament introuvable : id=" + medicamentId));

            // Vérifie le stock disponible
            if (medicament.getStockQuantite() < quantite) {
                throw new RuntimeException(
                    "Stock insuffisant pour " + medicament.getNom() +
                    ". Disponible : " + medicament.getStockQuantite() +
                    ", demandé : " + quantite);
            }

            // Calcule le sous-total de la ligne
            BigDecimal prixUnitaire = medicament.getPrix();
            BigDecimal sousTotal = prixUnitaire.multiply(BigDecimal.valueOf(quantite));

            // Crée la ligne de vente
            LigneVente ligne = new LigneVente();
            ligne.setVente(vente);
            ligne.setMedicament(medicament);
            ligne.setQuantite(quantite);
            ligne.setPrixUnitaire(prixUnitaire);
            ligne.setSousTotal(sousTotal);
            vente.getLignes().add(ligne);

            // Débite le stock du médicament
            medicament.setStockQuantite(medicament.getStockQuantite() - quantite);
            medicamentRepository.save(medicament);

            montantTotal = montantTotal.add(sousTotal);
        }

        // Finalise la vente
        vente.setMontantTotal(montantTotal);
        vente.setStatut(Vente.StatutVente.FINALISEE);
        Vente saved = venteRepository.save(vente);

        return venteToMap(saved);
    }

    /**
     * Récupère toutes les ventes.
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> findAll() {
        return venteRepository.findAll()
            .stream()
            .map(this::venteToMap)
            .collect(Collectors.toList());
    }

    /**
     * Récupère une vente par son ID.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> findById(Long id) {
        Vente vente = venteRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Vente non trouvée : id=" + id));
        return venteToMap(vente);
    }

    /**
     * Annule une vente et réapprovisionne le stock.
     */
    public Map<String, Object> annulerVente(Long id) {
        Vente vente = venteRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Vente non trouvée : id=" + id));

        if (vente.getStatut() == Vente.StatutVente.ANNULEE) {
            throw new RuntimeException("La vente est déjà annulée");
        }

        // Remet le stock pour chaque ligne
        for (LigneVente ligne : vente.getLignes()) {
            Medicament med = ligne.getMedicament();
            med.setStockQuantite(med.getStockQuantite() + ligne.getQuantite());
            medicamentRepository.save(med);
        }

        vente.setStatut(Vente.StatutVente.ANNULEE);
        return venteToMap(venteRepository.save(vente));
    }

    /**
     * Convertit une entité Vente en Map (pour la réponse JSON).
     */
    private Map<String, Object> venteToMap(Vente v) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", v.getId());
        map.put("nomClient", v.getNomClient());
        map.put("montantTotal", v.getMontantTotal());
        map.put("statut", v.getStatut());
        map.put("avecOrdonnance", v.getAvecOrdonnance());
        map.put("nomVendeur", v.getNomVendeur());
        map.put("dateVente", v.getDateVente());

        // Lignes de la vente
        List<Map<String, Object>> lignes = v.getLignes().stream().map(l -> {
            Map<String, Object> ligneMap = new HashMap<>();
            ligneMap.put("id", l.getId());
            ligneMap.put("medicamentId", l.getMedicament().getId());
            ligneMap.put("medicamentNom", l.getMedicament().getNom());
            ligneMap.put("quantite", l.getQuantite());
            ligneMap.put("prixUnitaire", l.getPrixUnitaire());
            ligneMap.put("sousTotal", l.getSousTotal());
            return ligneMap;
        }).collect(Collectors.toList());

        map.put("lignes", lignes);
        return map;
    }
}
