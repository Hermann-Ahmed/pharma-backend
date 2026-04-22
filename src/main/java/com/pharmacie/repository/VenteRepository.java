package com.pharmacie.repository;

import com.pharmacie.entity.Vente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository pour la gestion des ventes.
 */
@Repository
public interface VenteRepository extends JpaRepository<Vente, Long> {

    /**
     * Récupère les ventes entre deux dates
     */
    List<Vente> findByDateVenteBetween(LocalDateTime debut, LocalDateTime fin);

    /**
     * Récupère les ventes par statut
     */
    List<Vente> findByStatut(Vente.StatutVente statut);

    /**
     * Récupère les ventes finalisées entre deux dates
     * (utilisé pour les ventes du jour)
     */
    List<Vente> findByDateVenteBetweenAndStatut(
            LocalDateTime debut,
            LocalDateTime fin,
            Vente.StatutVente statut
    );

    /**
     * Chiffre d'affaires total des ventes finalisées
     */
    @Query("""
        SELECT COALESCE(SUM(v.montantTotal), 0)
        FROM Vente v
        WHERE v.statut = 'FINALISEE'
    """)
    BigDecimal calculateChiffreAffairesTotal();
}







//package com.pharmacie.repository;
//
//import com.pharmacie.entity.Vente;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.stereotype.Repository;
//import java.time.LocalDateTime;
//import java.util.List;
//
///**
// * Repository pour les ventes.
// */
//@Repository
//public interface VenteRepository extends JpaRepository<Vente, Long> {
//
//    /** Récupère les ventes entre deux dates (pour les rapports journaliers/mensuels) */
//    List<Vente> findByDateVenteBetween(LocalDateTime debut, LocalDateTime fin);
//
//    /** Ventes par statut */
//    List<Vente> findByStatut(Vente.StatutVente statut);
//
//    /**
//     * Calcule le chiffre d'affaires total des ventes finalisées.
//     * COALESCE gère le cas où il n'y a aucune vente (retourne 0 au lieu de null).
//     */
//    @Query("SELECT COALESCE(SUM(v.montantTotal), 0) FROM Vente v WHERE v.statut = 'FINALISEE'")
//    java.math.BigDecimal calculateChiffreAffairesTotal();
//
//    /** Ventes du jour */
//    @Query("SELECT v FROM Vente v WHERE DATE(v.dateVente) = CURRENT_DATE AND v.statut = 'FINALISEE'")
//    List<Vente> findVentesAujourdhui();
//}
