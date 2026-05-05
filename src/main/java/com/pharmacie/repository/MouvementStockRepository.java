package com.pharmacie.repository;

import com.pharmacie.entity.MouvementStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

// ===================== MOUVEMENT STOCK =====================
@Repository
public interface MouvementStockRepository extends JpaRepository<MouvementStock, Long> {

    /**
     * Historique d'un médicament spécifique
     */
    List<MouvementStock> findByMedicamentIdOrderByCreatedAtDesc(Long medicamentId);

    /**
     * Tous les mouvements dans une période donnée
     */
    List<MouvementStock> findByCreatedAtBetweenOrderByCreatedAtDesc(
            LocalDateTime debut, LocalDateTime fin);

    /**
     * Mouvements d'un type donné
     */
    List<MouvementStock> findByTypeOrderByCreatedAtDesc(MouvementStock.TypeMouvement type);

    /**
     * Les N derniers mouvements (pour le dashboard)
     */
    @Query("SELECT m FROM MouvementStock m ORDER BY m.createdAt DESC")
    List<MouvementStock> findLastMovements(org.springframework.data.domain.Pageable pageable);

    /**
     * Statistiques pour les rapports
     */
    @Query("SELECT m.type, COUNT(m), SUM(m.quantite) FROM MouvementStock m " +
            "WHERE m.createdAt BETWEEN :debut AND :fin GROUP BY m.type")
    List<Object[]> getStatsByPeriode(
            @Param("debut") LocalDateTime debut,
            @Param("fin") LocalDateTime fin);
}
