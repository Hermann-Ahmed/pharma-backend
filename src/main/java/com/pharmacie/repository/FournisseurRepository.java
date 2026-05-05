package com.pharmacie.repository;

import com.pharmacie.entity.Fournisseur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// ===================== FOURNISSEUR =====================
@Repository
public interface FournisseurRepository extends JpaRepository<Fournisseur, Long> {
    List<Fournisseur> findByActifTrue();

    List<Fournisseur> findByNomContainingIgnoreCase(String nom);

    boolean existsByNomIgnoreCase(String nom);
}
