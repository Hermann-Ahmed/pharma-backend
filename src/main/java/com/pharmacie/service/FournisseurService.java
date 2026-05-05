package com.pharmacie.service;

import com.pharmacie.entity.*;
import com.pharmacie.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service de gestion des fournisseurs et des commandes de réapprovisionnement.
 *
 * Flux d'une commande :
 * 1. Création (BROUILLON) - on liste les médicaments à commander
 * 2. Envoi (ENVOYEE) - commande transmise au fournisseur
 * 3. Réception (RECUE) - les médicaments arrivent, le stock est automatiquement mis à jour
 */
@Service
@RequiredArgsConstructor
@Transactional
public class FournisseurService {

    private final FournisseurRepository fournisseurRepository;
    private final CommandeFournisseurRepository commandeRepository;
    private final MedicamentRepository medicamentRepository;
    private final MouvementStockService mouvementStockService;

    // ===================== FOURNISSEURS =====================

    @Transactional(readOnly = true)
    public List<Map<String, Object>> findAllFournisseurs() {
        return fournisseurRepository.findAll().stream()
                .map(this::fournisseurToMap).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Map<String, Object> findFournisseurById(Long id) {
        return fournisseurToMap(getFournisseurOrThrow(id));
    }

    public Map<String, Object> createFournisseur(Map<String, Object> data) {
        String nom = (String) data.get("nom");
        if (fournisseurRepository.existsByNomIgnoreCase(nom)) {
            throw new RuntimeException("Un fournisseur avec ce nom existe déjà : " + nom);
        }
        Fournisseur f = Fournisseur.builder()
                .nom(nom)
                .nomContact((String) data.get("nomContact"))
                .email((String) data.get("email"))
                .telephone((String) data.get("telephone"))
                .adresse((String) data.get("adresse"))
                .ville((String) data.get("ville"))
                .pays((String) data.getOrDefault("pays", "Tchad"))
                .notes((String) data.get("notes"))
                .actif(true)
                .build();

        if (data.get("delaiLivraisonJours") != null) {
            f.setDelaiLivraisonJours(Integer.parseInt(data.get("delaiLivraisonJours").toString()));
        }
        return fournisseurToMap(fournisseurRepository.save(f));
    }

    public Map<String, Object> updateFournisseur(Long id, Map<String, Object> data) {
        Fournisseur f = getFournisseurOrThrow(id);
        if (data.get("nom") != null)        f.setNom((String) data.get("nom"));
        if (data.get("nomContact") != null) f.setNomContact((String) data.get("nomContact"));
        if (data.get("email") != null)      f.setEmail((String) data.get("email"));
        if (data.get("telephone") != null)  f.setTelephone((String) data.get("telephone"));
        if (data.get("adresse") != null)    f.setAdresse((String) data.get("adresse"));
        if (data.get("ville") != null)      f.setVille((String) data.get("ville"));
        if (data.get("actif") != null)      f.setActif((Boolean) data.get("actif"));
        if (data.get("notes") != null)      f.setNotes((String) data.get("notes"));
        return fournisseurToMap(fournisseurRepository.save(f));
    }

    // ===================== COMMANDES =====================

    @Transactional(readOnly = true)
    public List<Map<String, Object>> findAllCommandes() {
        return commandeRepository.findAll().stream()
                .sorted(Comparator.comparing(CommandeFournisseur::getCreatedAt).reversed())
                .map(this::commandeToMap).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Map<String, Object> findCommandeById(Long id) {
        return commandeToMap(getCommandeOrThrow(id));
    }

    /**
     * Crée une commande fournisseur (statut BROUILLON).
     *
     * Body attendu :
     * {
     *   "fournisseurId": 1,
     *   "dateLivraisonPrevue": "2025-02-01",
     *   "notes": "Urgent",
     *   "lignes": [
     *     { "medicamentId": 1, "quantiteCommandee": 50, "prixUnitaireAchat": 300 }
     *   ]
     * }
     */
    public Map<String, Object> createCommande(Map<String, Object> data, String creePar) {
        Long fournisseurId = Long.valueOf(data.get("fournisseurId").toString());
        Fournisseur fournisseur = getFournisseurOrThrow(fournisseurId);

        CommandeFournisseur commande = new CommandeFournisseur();
        commande.setFournisseur(fournisseur);
        commande.setNumeroBon(generateNumeroBon());
        commande.setStatut(CommandeFournisseur.StatutCommande.BROUILLON);
        commande.setCreePar(creePar);
        commande.setNotes((String) data.get("notes"));

        if (data.get("dateLivraisonPrevue") != null) {
            commande.setDateLivraisonPrevue(LocalDate.parse((String) data.get("dateLivraisonPrevue")));
        }

        // Ajoute les lignes de commande
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> lignesData = (List<Map<String, Object>>) data.get("lignes");
        BigDecimal total = BigDecimal.ZERO;

        for (Map<String, Object> ligneData : lignesData) {
            Long medId = Long.valueOf(ligneData.get("medicamentId").toString());
            Medicament medicament = medicamentRepository.findById(medId)
                    .orElseThrow(() -> new RuntimeException("Médicament non trouvé : id=" + medId));

            int qte = Integer.parseInt(ligneData.get("quantiteCommandee").toString());
            BigDecimal prix = new BigDecimal(ligneData.get("prixUnitaireAchat").toString());
            BigDecimal sousTotal = prix.multiply(BigDecimal.valueOf(qte));

            LigneCommande ligne = new LigneCommande();
            ligne.setCommande(commande);
            ligne.setMedicament(medicament);
            ligne.setQuantiteCommandee(qte);
            ligne.setQuantiteRecue(0);
            ligne.setPrixUnitaireAchat(prix);
            ligne.setSousTotal(sousTotal);
            commande.getLignes().add(ligne);
            total = total.add(sousTotal);
        }

        commande.setMontantTotal(total);
        return commandeToMap(commandeRepository.save(commande));
    }

    /**
     * Change le statut d'une commande.
     * Si passage à RECUE, met à jour le stock et crée des MouvementStock.
     */
    public Map<String, Object> changerStatut(Long id, String statut,
                                             Map<String, Object> data, String creePar) {
        CommandeFournisseur commande = getCommandeOrThrow(id);
        CommandeFournisseur.StatutCommande nouveauStatut =
                CommandeFournisseur.StatutCommande.valueOf(statut);

        // Actions spéciales lors de la réception
        if (nouveauStatut == CommandeFournisseur.StatutCommande.RECUE ||
                nouveauStatut == CommandeFournisseur.StatutCommande.RECUE_PARTIELLEMENT) {

            commande.setDateLivraisonReelle(LocalDate.now());

            // Met à jour le stock pour chaque ligne reçue
            for (LigneCommande ligne : commande.getLignes()) {
                int qteRecue = ligne.getQuantiteCommandee(); // Par défaut = tout reçu

                // Si livraison partielle, utiliser les quantités reçues du body
                if (data != null && data.containsKey("quantitesRecues")) {
                    @SuppressWarnings("unchecked")
                    Map<String, Integer> qtes = (Map<String, Integer>) data.get("quantitesRecues");
                    qteRecue = qtes.getOrDefault(ligne.getId().toString(), ligne.getQuantiteCommandee());
                }

                ligne.setQuantiteRecue(qteRecue);
                Medicament med = ligne.getMedicament();
                int stockAvant = med.getStockQuantite();
                med.setStockQuantite(stockAvant + qteRecue);
                medicamentRepository.save(med);

                // Enregistre le mouvement de stock
                mouvementStockService.enregistrer(
                        med,
                        MouvementStock.TypeMouvement.ENTREE,
                        qteRecue,
                        stockAvant,
                        "Réception commande " + commande.getNumeroBon(),
                        commande.getId(),
                        "COMMANDE",
                        creePar
                );
            }
        }

        if (nouveauStatut == CommandeFournisseur.StatutCommande.ENVOYEE) {
            commande.setDateCommande(LocalDate.now());
        }

        commande.setStatut(nouveauStatut);
        return commandeToMap(commandeRepository.save(commande));
    }

    // ===================== HELPERS =====================

    private Fournisseur getFournisseurOrThrow(Long id) {
        return fournisseurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Fournisseur non trouvé : id=" + id));
    }

    private CommandeFournisseur getCommandeOrThrow(Long id) {
        return commandeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Commande non trouvée : id=" + id));
    }

    /** Génère un numéro de bon de commande unique : BC-YYYYMMDD-XXXX */
    private String generateNumeroBon() {
        String date = LocalDate.now().toString().replace("-", "");
        String suffix = String.format("%04d", (int)(Math.random() * 10000));
        return "BC-" + date + "-" + suffix;
    }

    private Map<String, Object> fournisseurToMap(Fournisseur f) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", f.getId());
        m.put("nom", f.getNom());
        m.put("nomContact", f.getNomContact());
        m.put("email", f.getEmail());
        m.put("telephone", f.getTelephone());
        m.put("adresse", f.getAdresse());
        m.put("ville", f.getVille());
        m.put("pays", f.getPays());
        m.put("delaiLivraisonJours", f.getDelaiLivraisonJours());
        m.put("actif", f.getActif());
        m.put("notes", f.getNotes());
        m.put("createdAt", f.getCreatedAt());
        m.put("nbCommandes", f.getCommandes().size());
        return m;
    }

    private Map<String, Object> commandeToMap(CommandeFournisseur c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.getId());
        m.put("numeroBon", c.getNumeroBon());
        m.put("fournisseurId", c.getFournisseur().getId());
        m.put("fournisseurNom", c.getFournisseur().getNom());
        m.put("statut", c.getStatut());
        m.put("dateCommande", c.getDateCommande());
        m.put("dateLivraisonPrevue", c.getDateLivraisonPrevue());
        m.put("dateLivraisonReelle", c.getDateLivraisonReelle());
        m.put("montantTotal", c.getMontantTotal());
        m.put("notes", c.getNotes());
        m.put("creePar", c.getCreePar());
        m.put("createdAt", c.getCreatedAt());

        List<Map<String, Object>> lignes = c.getLignes().stream().map(l -> {
            Map<String, Object> lm = new LinkedHashMap<>();
            lm.put("id", l.getId());
            lm.put("medicamentId", l.getMedicament().getId());
            lm.put("medicamentNom", l.getMedicament().getNom());
            lm.put("quantiteCommandee", l.getQuantiteCommandee());
            lm.put("quantiteRecue", l.getQuantiteRecue());
            lm.put("prixUnitaireAchat", l.getPrixUnitaireAchat());
            lm.put("sousTotal", l.getSousTotal());
            return lm;
        }).collect(Collectors.toList());
        m.put("lignes", lignes);
        return m;
    }
}