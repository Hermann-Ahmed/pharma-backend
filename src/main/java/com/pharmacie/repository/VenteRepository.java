package com.pharmacie.repository;

import com.pharmacie.entity.Vente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository pour les ventes — version étendue avec requêtes pour les rapports.
 * Remplace l'ancien VenteRepository.java
 */
@Repository
public interface VenteRepository extends JpaRepository<Vente, Long> {

    List<Vente> findByDateVenteBetween(LocalDateTime debut, LocalDateTime fin);
    List<Vente> findByStatut(Vente.StatutVente statut);

    List<Vente> findByDateVenteBetweenAndStatut(
            LocalDateTime debut,
            LocalDateTime fin,
            Vente.StatutVente statut
    );

    @Query("SELECT COALESCE(SUM(v.montantTotal), 0) FROM Vente v WHERE v.statut = 'FINALISEE'")
    BigDecimal calculateChiffreAffairesTotal();

//    @Query("SELECT v FROM Vente v " +
//            "WHERE v.dateVente >= :debut " +
//            "AND v.dateVente < :fin " +
//            "AND v.statut = com.pharmacie.entity.Vente.StatutVente.FINALISEE")
//    List<Vente> findVentesAujourdhui(
//            @Param("debut") LocalDateTime debut,
//            @Param("fin") LocalDateTime fin
//    );

    /**
     * Agrège les ventes par jour pour les graphiques.
     * Retourne : [date (String), montantTotal, nbVentes]
     */
    @Query("SELECT CAST(v.dateVente AS date), " +
            "SUM(v.montantTotal), COUNT(v) " +
            "FROM Vente v " +
            "WHERE v.statut = 'FINALISEE' AND v.dateVente >= :debut " +
            "GROUP BY CAST(v.dateVente AS date) " +
            "ORDER BY CAST(v.dateVente AS date)")
    List<Object[]> getVentesParJour(@Param("debut") LocalDateTime debut);

    /**
     * Top N médicaments les plus vendus (quantité + montant).
     * Retourne : [nomMedicament, quantiteTotale, montantTotal]
     */
    @Query("SELECT l.medicament.nom, SUM(l.quantite), SUM(l.sousTotal) " +
            "FROM LigneVente l " +
            "WHERE l.vente.statut = 'FINALISEE' " +
            "GROUP BY l.medicament.nom " +
            "ORDER BY SUM(l.quantite) DESC")
    List<Object[]> getTopMedicamentsVendus(org.springframework.data.domain.Pageable pageable);

    default List<Object[]> getTopMedicamentsVendus(int limit) {
        return getTopMedicamentsVendus(
                org.springframework.data.domain.PageRequest.of(0, limit));
    }

    /**
     * Répartition des ventes par catégorie de médicament.
     * Retourne : [categorie, montantTotal, nbVentes]
     */
    @Query("SELECT l.medicament.categorie, SUM(l.sousTotal), COUNT(DISTINCT l.vente) " +
            "FROM LigneVente l " +
            "WHERE l.vente.statut = 'FINALISEE' " +
            "GROUP BY l.medicament.categorie " +
            "ORDER BY SUM(l.sousTotal) DESC")
    List<Object[]> getVentesParCategorie();
}