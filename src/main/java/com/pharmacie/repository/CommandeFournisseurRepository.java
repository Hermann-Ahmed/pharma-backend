package com.pharmacie.repository;

import com.pharmacie.entity.CommandeFournisseur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// ===================== COMMANDE FOURNISSEUR =====================
@Repository
public interface CommandeFournisseurRepository extends JpaRepository<CommandeFournisseur, Long> {
    List<CommandeFournisseur> findByFournisseurId(Long fournisseurId);

    List<CommandeFournisseur> findByStatut(CommandeFournisseur.StatutCommande statut);

    Optional<CommandeFournisseur> findByNumeroBon(String numeroBon);

    /**
     * Nombre de commandes par statut (pour le dashboard)
     */
    @Query("SELECT c.statut, COUNT(c) FROM CommandeFournisseur c GROUP BY c.statut")
    List<Object[]> countByStatut();
}
