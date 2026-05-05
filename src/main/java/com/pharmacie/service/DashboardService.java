package com.pharmacie.service;

import com.pharmacie.entity.Vente;
import com.pharmacie.repository.MedicamentRepository;
import com.pharmacie.repository.VenteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;


/**
 * Service pour les statistiques du tableau de bord.
 * Agrège les données depuis plusieurs repositories.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final MedicamentRepository medicamentRepository;
    private final VenteRepository venteRepository;

    /**
     * Retourne toutes les statistiques pour le dashboard.
     */
    public Map<String, Object> getStatistiques() {
        Map<String, Object> stats = new HashMap<>();

        // Nombre total de médicaments
        stats.put("totalMedicaments", medicamentRepository.count());

        // Médicaments en alerte de stock
        stats.put(
                "medicamentsEnAlerte",
                medicamentRepository.findMedicamentsEnAlerte().size()
        );

        // Médicaments expirant dans 30 jours
        stats.put(
                "medicamentsBientotPerimes",
                medicamentRepository.findByDateExpirationBefore(
                        LocalDate.now().plusDays(30)
                ).size()
        );

        // Chiffre d'affaires total
        stats.put(
                "chiffreAffairesTotal",
                venteRepository.calculateChiffreAffairesTotal()
        );

        // 🔥 VENTES DU JOUR (calculées PROPREMENT)
        LocalDate today = LocalDate.now();
        LocalDateTime debutJour = today.atStartOfDay();
        LocalDateTime finJour = today.plusDays(1).atStartOfDay();

        stats.put(
                "ventesAujourdhui",
                venteRepository.findByDateVenteBetweenAndStatut(
                        debutJour,
                        finJour,
                        Vente.StatutVente.FINALISEE
                ).size()
        );

        // Nombre total de ventes
        stats.put("totalVentes", venteRepository.count());
        

        return stats;
    }

}








//package com.pharmacie.service;
//
//import com.pharmacie.repository.MedicamentRepository;
//import com.pharmacie.repository.VenteRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.LocalDate;
//import java.util.HashMap;
//import java.util.Map;
//
///**
// * Service pour les statistiques du tableau de bord.
// * Agrège les données depuis plusieurs repositories.
// */
//@Service
//@RequiredArgsConstructor
//@Transactional(readOnly = true)
//public class DashboardService {
//
//    private final MedicamentRepository medicamentRepository;
//    private final VenteRepository venteRepository;
//
//    /**
//     * Retourne toutes les statistiques pour le dashboard.
//     */
//    public Map<String, Object> getStatistiques() {
//        Map<String, Object> stats = new HashMap<>();
//
//        // Nombre total de médicaments
//        stats.put("totalMedicaments", medicamentRepository.count());
//
//        // Médicaments en alerte de stock
//        stats.put("medicamentsEnAlerte", medicamentRepository.findMedicamentsEnAlerte().size());
//
//        // Médicaments expirant dans 30 jours
//        stats.put("medicamentsBientotPerimes",
//            medicamentRepository.findByDateExpirationBefore(
//                LocalDate.now().plusDays(30)).size());
//
//        // Chiffre d'affaires total
//        stats.put("chiffreAffairesTotal", venteRepository.calculateChiffreAffairesTotal());
//
//        // Ventes d'aujourd'hui
//        stats.put("ventesAujourdhui", venteRepository.findVentesAujourdhui().size());
//
//        // Nombre total de ventes
//        stats.put("totalVentes", venteRepository.count());
//
//        return stats;
//    }
//}
