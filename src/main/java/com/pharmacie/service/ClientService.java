package com.pharmacie.service;

import com.pharmacie.entity.Client;
import com.pharmacie.entity.Ordonnance;
import com.pharmacie.repository.ClientRepository;
import com.pharmacie.repository.OrdonnanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service de gestion des clients et de leurs ordonnances.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ClientService {

    private final ClientRepository clientRepository;
    private final OrdonnanceRepository ordonnanceRepository;
    private final MouvementStockService mouvementStockService;

    // ===================== CLIENTS =====================

    @Transactional(readOnly = true)
    public List<Map<String, Object>> findAllClients() {
        return clientRepository.findAll().stream()
                .map(this::clientToMap)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Map<String, Object> findClientById(Long id) {
        return clientToMap(getClientOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> searchClients(String query) {
        return clientRepository
                .findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(query, query)
                .stream().map(this::clientToMap).collect(Collectors.toList());
    }

    public Map<String, Object> createClient(Map<String, Object> data) {
        Client client = Client.builder()
                .nom((String) data.get("nom"))
                .prenom((String) data.get("prenom"))
                .telephone((String) data.get("telephone"))
                .email((String) data.get("email"))
                .adresse((String) data.get("adresse"))
                .allergies((String) data.get("allergies"))
                .notes((String) data.get("notes"))
                .build();

        if (data.get("dateNaissance") != null) {
            client.setDateNaissance(LocalDate.parse((String) data.get("dateNaissance")));
        }

        return clientToMap(clientRepository.save(client));
    }

    public Map<String, Object> updateClient(Long id, Map<String, Object> data) {
        Client client = getClientOrThrow(id);
        if (data.get("nom") != null)       client.setNom((String) data.get("nom"));
        if (data.get("prenom") != null)    client.setPrenom((String) data.get("prenom"));
        if (data.get("telephone") != null) client.setTelephone((String) data.get("telephone"));
        if (data.get("email") != null)     client.setEmail((String) data.get("email"));
        if (data.get("adresse") != null)   client.setAdresse((String) data.get("adresse"));
        if (data.get("allergies") != null) client.setAllergies((String) data.get("allergies"));
        if (data.get("notes") != null)     client.setNotes((String) data.get("notes"));
        if (data.get("dateNaissance") != null) {
            client.setDateNaissance(LocalDate.parse((String) data.get("dateNaissance")));
        }
        return clientToMap(clientRepository.save(client));
    }

    public void deleteClient(Long id) {
        if (!clientRepository.existsById(id)) {
            throw new RuntimeException("Client non trouvé : id=" + id);
        }
        clientRepository.deleteById(id);
    }

    // ===================== ORDONNANCES =====================

    @Transactional(readOnly = true)
    public List<Map<String, Object>> findOrdonnancesByClient(Long clientId) {
        return ordonnanceRepository.findByClientId(clientId).stream()
                .map(this::ordonnanceToMap)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> findAllOrdonnances() {
        return ordonnanceRepository.findAll().stream()
                .map(this::ordonnanceToMap)
                .collect(Collectors.toList());
    }

    public Map<String, Object> createOrdonnance(Long clientId, Map<String, Object> data) {
        Client client = getClientOrThrow(clientId);

        Ordonnance ordonnance = Ordonnance.builder()
                .client(client)
                .nomMedecin((String) data.get("nomMedecin"))
                .specialiteMedecin((String) data.get("specialiteMedecin"))
                .dateEmission(LocalDate.parse((String) data.get("dateEmission")))
                .numeroReference(generateNumeroOrdonnance())
                .notes((String) data.get("notes"))
                .statut(Ordonnance.StatutOrdonnance.EN_ATTENTE)
                .build();

        if (data.get("dateExpiration") != null) {
            ordonnance.setDateExpiration(LocalDate.parse((String) data.get("dateExpiration")));
        }

        return ordonnanceToMap(ordonnanceRepository.save(ordonnance));
    }

    public Map<String, Object> updateStatutOrdonnance(Long id, String statut) {
        Ordonnance ordonnance = ordonnanceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ordonnance non trouvée : id=" + id));
        ordonnance.setStatut(Ordonnance.StatutOrdonnance.valueOf(statut));
        return ordonnanceToMap(ordonnanceRepository.save(ordonnance));
    }

    // ===================== HELPERS =====================

    private Client getClientOrThrow(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client non trouvé : id=" + id));
    }

    /** Génère un numéro d'ordonnance unique : ORD-YYYYMMDD-XXXX */
    private String generateNumeroOrdonnance() {
        String date = LocalDate.now().toString().replace("-", "");
        String suffix = String.format("%04d", (int)(Math.random() * 10000));
        return "ORD-" + date + "-" + suffix;
    }

    private Map<String, Object> clientToMap(Client c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.getId());
        m.put("nom", c.getNom());
        m.put("prenom", c.getPrenom());
        m.put("telephone", c.getTelephone());
        m.put("email", c.getEmail());
        m.put("adresse", c.getAdresse());
        m.put("dateNaissance", c.getDateNaissance());
        m.put("allergies", c.getAllergies());
        m.put("notes", c.getNotes());
        m.put("createdAt", c.getCreatedAt());
        m.put("nbOrdonnances", c.getOrdonnances().size());
        return m;
    }

    private Map<String, Object> ordonnanceToMap(Ordonnance o) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", o.getId());
        m.put("numeroReference", o.getNumeroReference());
        m.put("clientId", o.getClient().getId());
        m.put("clientNom", o.getClient().getNom() + " " + o.getClient().getPrenom());
        m.put("nomMedecin", o.getNomMedecin());
        m.put("specialiteMedecin", o.getSpecialiteMedecin());
        m.put("dateEmission", o.getDateEmission());
        m.put("dateExpiration", o.getDateExpiration());
        m.put("statut", o.getStatut());
        m.put("notes", o.getNotes());
        m.put("createdAt", o.getCreatedAt());
        return m;
    }
}