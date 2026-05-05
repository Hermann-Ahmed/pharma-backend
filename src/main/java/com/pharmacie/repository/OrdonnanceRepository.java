package com.pharmacie.repository;

import com.pharmacie.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// ===================== ORDONNANCE =====================
@Repository
public interface OrdonnanceRepository extends JpaRepository<Ordonnance, Long> {
    List<Ordonnance> findByClientId(Long clientId);
    List<Ordonnance> findByStatut(Ordonnance.StatutOrdonnance statut);
    Optional<Ordonnance> findByNumeroReference(String numeroReference);
}

