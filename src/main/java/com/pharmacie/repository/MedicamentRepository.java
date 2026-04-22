package com.pharmacie.repository;

import com.pharmacie.entity.Medicament;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

/**
 * Repository pour l'entité Medicament.
 * JpaRepository fournit automatiquement les méthodes CRUD :
 * save(), findById(), findAll(), deleteById(), count(), etc.
 * 
 * Spring Data JPA génère les requêtes SQL à partir du nom des méthodes.
 * Ex: findByNomContainingIgnoreCase → SELECT * FROM medicaments WHERE LOWER(nom) LIKE %term%
 */
@Repository
public interface MedicamentRepository extends JpaRepository<Medicament, Long> {

    /**
     * Recherche des médicaments dont le nom contient le terme (insensible à la casse).
     * Utile pour la barre de recherche.
     */
    List<Medicament> findByNomContainingIgnoreCase(String nom);

    /**
     * Récupère tous les médicaments d'une catégorie donnée.
     */
    List<Medicament> findByCategorie(String categorie);

    /**
     * Médicaments dont le stock est inférieur ou égal au seuil d'alerte.
     * Utilisé pour afficher les alertes de stock faible.
     */
    @Query("SELECT m FROM Medicament m WHERE m.stockQuantite <= m.seuilAlerte")
    List<Medicament> findMedicamentsEnAlerte();

    /**
     * Médicaments qui expirent avant une date donnée.
     * Permet d'alerter sur les produits bientôt périmés.
     */
    List<Medicament> findByDateExpirationBefore(LocalDate date);

    /**
     * Vérifie si un médicament avec ce nom existe déjà (pour éviter les doublons).
     */
    boolean existsByNomIgnoreCase(String nom);

    /**
     * Compte le nombre de médicaments par catégorie (pour les statistiques du dashboard).
     */
    @Query("SELECT m.categorie, COUNT(m) FROM Medicament m GROUP BY m.categorie")
    List<Object[]> countByCategorie();
}
