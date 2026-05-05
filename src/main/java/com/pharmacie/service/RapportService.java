package com.pharmacie.service;

import com.pharmacie.entity.MouvementStock;
import com.pharmacie.entity.Vente;
import com.pharmacie.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service de génération des rapports.
 * Utilise findByDateVenteBetweenAndStatut (votre implémentation) pour filtrer les ventes FINALISEES.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RapportService {

    private final VenteRepository venteRepository;
    private final MedicamentRepository medicamentRepository;
    private final MouvementStockRepository mouvementStockRepository;
    private final CommandeFournisseurRepository commandeRepository;

    public List<Map<String, Object>> getVentesParJour(int nbJours) {
        LocalDateTime debut = LocalDateTime.now().minusDays(nbJours);
        List<Object[]> rows = venteRepository.getVentesParJour(debut);

        Map<String, Map<String, Object>> parDate = new LinkedHashMap<>();
        for (Object[] row : rows) {
            String date = row[0].toString();
            Map<String, Object> entry = new HashMap<>();
            entry.put("date", date);
            entry.put("montant", row[1] != null ? row[1] : 0);
            entry.put("nbVentes", row[2] != null ? row[2] : 0);
            parDate.put(date, entry);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = nbJours - 1; i >= 0; i--) {
            String date = LocalDate.now().minusDays(i).toString();
            result.add(parDate.getOrDefault(date,
                    Map.of("date", date, "montant", 0, "nbVentes", 0)));
        }
        return result;
    }

    public List<Map<String, Object>> getTopMedicamentsVendus(int limit) {
        return venteRepository.getTopMedicamentsVendus(limit).stream()
                .map(row -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("medicamentNom",  row[0]);
                    m.put("quantiteTotale", row[1]);
                    m.put("montantTotal",   row[2]);
                    return m;
                }).collect(Collectors.toList());
    }

    public List<Map<String, Object>> getVentesParCategorie() {
        return venteRepository.getVentesParCategorie().stream()
                .map(row -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("categorie", row[0]);
                    m.put("montant",   row[1]);
                    m.put("nbVentes",  row[2]);
                    return m;
                }).collect(Collectors.toList());
    }

    public Map<String, Object> getRapportStock() {
        Map<String, Object> rapport = new LinkedHashMap<>();
        rapport.put("totalMedicaments",  medicamentRepository.count());
        rapport.put("medicamentsEnAlerte", medicamentRepository.findMedicamentsEnAlerte().size());
        rapport.put("bientotPerimes",
                medicamentRepository.findByDateExpirationBefore(LocalDate.now().plusDays(30)).size());

        BigDecimal valeurStock = medicamentRepository.findAll().stream()
                .map(m -> m.getPrix().multiply(BigDecimal.valueOf(m.getStockQuantite())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        rapport.put("valeurTotaleStock", valeurStock);

        rapport.put("parCategorie", medicamentRepository.countByCategorie().stream()
                .map(row -> Map.of("categorie", row[0], "count", row[1]))
                .collect(Collectors.toList()));

        rapport.put("alertesStock", medicamentRepository.findMedicamentsEnAlerte().stream()
                .map(m -> Map.of(
                        "id",         m.getId(),
                        "nom",        m.getNom(),
                        "categorie",  m.getCategorie(),
                        "stockActuel",m.getStockQuantite(),
                        "seuilAlerte",m.getSeuilAlerte()
                )).collect(Collectors.toList()));

        return rapport;
    }

    /**
     * Rapport ventes sur une période.
     * ✅ Utilise votre méthode findByDateVenteBetweenAndStatut.
     */
    public Map<String, Object> getRapportVentes(LocalDate debut, LocalDate fin) {
        LocalDateTime debutDT = debut.atStartOfDay();
        LocalDateTime finDT   = fin.atTime(23, 59, 59);

        List<Vente> ventesFinalisees = venteRepository.findByDateVenteBetweenAndStatut(
                debutDT, finDT, Vente.StatutVente.FINALISEE);

        BigDecimal caTotal = ventesFinalisees.stream()
                .map(Vente::getMontantTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int nbJours = (int)(fin.toEpochDay() - debut.toEpochDay() + 1);

        Map<String, Object> rapport = new LinkedHashMap<>();
        rapport.put("periode",          Map.of("debut", debut, "fin", fin));
        rapport.put("ventesFinalisees", ventesFinalisees.size());
        rapport.put("chiffreAffaires",  caTotal);
        rapport.put("ventesParJour",    getVentesParJour(Math.min(nbJours, 90)));
        rapport.put("topMedicaments",   getTopMedicamentsVendus(10));
        rapport.put("parCategorie",     getVentesParCategorie());
        return rapport;
    }

    /**
     * Stats enrichies pour le dashboard.
     */
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalMedicaments",    medicamentRepository.count());
        stats.put("medicamentsEnAlerte", medicamentRepository.findMedicamentsEnAlerte().size());
        stats.put("bientotPerimes",
                medicamentRepository.findByDateExpirationBefore(LocalDate.now().plusDays(30)).size());
        stats.put("chiffreAffairesTotal",venteRepository.calculateChiffreAffairesTotal());
//        stats.put("ventesAujourdhui",    venteRepository.findVentesAujourdhui(
//                LocalDate.now().atStartOfDay(),
//                LocalDate.now().plusDays(1).atStartOfDay()
//        ).size());
        stats.put("totalVentes",         venteRepository.count());
        stats.put("commandesEnAttente",
                commandeRepository.findByStatut(
                        com.pharmacie.entity.CommandeFournisseur.StatutCommande.ENVOYEE).size());

        BigDecimal valeurStock = medicamentRepository.findAll().stream()
                .map(m -> m.getPrix().multiply(BigDecimal.valueOf(m.getStockQuantite())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("valeurStock",         valeurStock);
        stats.put("ventesParJour7j",     getVentesParJour(7));
        stats.put("topMedicaments5",     getTopMedicamentsVendus(5));
        stats.put("ventesParCategorie",  getVentesParCategorie());

        stats.put("derniersMovements",
                mouvementStockRepository
                        .findLastMovements(org.springframework.data.domain.PageRequest.of(0, 10))
                        .stream().map(m -> Map.of(
                                "medicamentNom", m.getMedicament().getNom(),
                                "type",          m.getType(),
                                "quantite",      m.getQuantite(),
                                "createdAt",     m.getCreatedAt()
                        )).collect(Collectors.toList()));

        return stats;
    }
}