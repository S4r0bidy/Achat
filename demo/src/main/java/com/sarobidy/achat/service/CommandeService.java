package com.sarobidy.achat.service;

import com.sarobidy.achat.domain.*;
import com.sarobidy.achat.repository.BonCommandeRepository;
import com.sarobidy.achat.repository.ConsultationRepository;
import com.sarobidy.achat.repository.DemandeAchatRepository;
import com.sarobidy.achat.repository.ProformaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

/** Bon de commande genere a partir des lignes approuvees de l'offre retenue. */
@Service
public class CommandeService {

    private final BonCommandeRepository commandes;
    private final DemandeAchatRepository demandes;
    private final ConsultationRepository consultations;
    private final ProformaRepository proformas;
    private final ReferenceService references;
    private final AuditService audit;

    public CommandeService(BonCommandeRepository commandes, DemandeAchatRepository demandes,
                           ConsultationRepository consultations, ProformaRepository proformas,
                           ReferenceService references, AuditService audit) {
        this.commandes = commandes;
        this.demandes = demandes;
        this.consultations = consultations;
        this.proformas = proformas;
        this.references = references;
        this.audit = audit;
    }

    public BonCommande charger(Long id) {
        return commandes.findById(id).orElseThrow(() -> new MetierException("Bon de commande introuvable"));
    }

    public List<BonCommande> lister() {
        return commandes.findAllByOrderByDateCreationDesc();
    }

    @Transactional
    public BonCommande creerDepuisDemande(Long demandeId, Utilisateur auteur) {
        DemandeAchat demande = demandes.findById(demandeId)
                .orElseThrow(() -> new MetierException("Demande introuvable"));
        if (demande.getStatut() != StatutDemande.APPROUVEE) {
            throw new MetierException("Le bon de commande exige une demande approuvee");
        }
        if (commandes.existsByDemandeId(demande.getId())) {
            throw new MetierException("Un bon de commande existe deja pour cette demande");
        }
        Consultation consultation = consultations.findByDemandeId(demande.getId()).stream().findFirst()
                .orElseThrow(() -> new MetierException("Aucune consultation pour cette demande"));
        Proforma retenue = proformas.findByConsultationId(consultation.getId()).stream()
                .filter(Proforma::isRetenue)
                .findFirst()
                .orElseThrow(() -> new MetierException("Aucune offre retenue"));

        BonCommande commande = new BonCommande();
        commande.setReference(references.suivante("BC", commandes::existsByReference));
        commande.setDemande(demande);
        commande.setFournisseur(retenue.getFournisseur());
        commande.setProforma(retenue);
        commande.setStatut(StatutCommande.BROUILLON);
        commande.setCreePar(auteur);
        commande.setDelaiLivraisonJours(retenue.getDelaiLivraisonJours());
        commande.setDelaiPaiementJours(retenue.getDelaiPaiementJours());
        commande.setObservations(retenue.getConditions());

        for (LigneProforma ligneProforma : retenue.getLignes()) {
            if (ligneProforma.getQuantite().signum() <= 0) {
                continue;
            }
            LigneCommande ligne = new LigneCommande();
            ligne.setArticle(ligneProforma.getLigneDemande().getArticle());
            ligne.setDesignation(ligneProforma.getDesignation());
            ligne.setQuantite(ligneProforma.getQuantite());
            ligne.setPrixUnitaire(ligneProforma.getPrixUnitaire());
            ligne.setTauxTva(ligneProforma.getTauxTva());
            commande.addLigne(ligne);
        }
        if (commande.getLignes().isEmpty()) {
            throw new MetierException("Aucune ligne approuvee a commander");
        }
        recalculer(commande);
        commandes.save(commande);
        audit.historique(TypeDocument.COMMANDE, commande.getId(), commande.getReference(),
                "Creation du bon de commande", null, StatutCommande.BROUILLON.name(),
                "Demande " + demande.getReference());
        return commande;
    }

    private void recalculer(BonCommande commande) {
        BigDecimal ht = commande.getLignes().stream().map(LigneCommande::getMontantHt)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal tva = commande.getLignes().stream().map(LigneCommande::getMontantTva)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        commande.setMontantHt(ht.setScale(2, RoundingMode.HALF_UP));
        commande.setMontantTva(tva.setScale(2, RoundingMode.HALF_UP));
        commande.setMontantTtc(commande.getMontantHt().add(commande.getMontantTva()));
    }

    @Transactional
    public BonCommande emettre(Long commandeId) {
        BonCommande commande = charger(commandeId);
        if (commande.getStatut() != StatutCommande.BROUILLON) {
            throw new MetierException("Seul un bon de commande en brouillon peut etre emis");
        }
        commande.setStatut(StatutCommande.EMISE);
        commande.setDateEmission(LocalDate.now());
        commandes.save(commande);
        DemandeAchat demande = commande.getDemande();
        demande.setStatut(StatutDemande.COMMANDEE);
        demandes.save(demande);
        audit.historique(TypeDocument.COMMANDE, commande.getId(), commande.getReference(),
                "Emission du bon de commande", StatutCommande.BROUILLON.name(),
                StatutCommande.EMISE.name(), "Transmission au fournisseur " + commande.getFournisseur().getNom());
        return commande;
    }

    @Transactional
    public BonCommande cloturer(Long commandeId) {
        BonCommande commande = charger(commandeId);
        if (commande.getStatut() == StatutCommande.CLOTUREE) {
            throw new MetierException("Ce bon de commande est deja cloture");
        }
        StatutCommande ancien = commande.getStatut();
        commande.setStatut(StatutCommande.CLOTUREE);
        commande.setDateCloture(LocalDate.now());
        commandes.save(commande);
        audit.historique(TypeDocument.COMMANDE, commande.getId(), commande.getReference(),
                "Cloture du bon de commande", ancien.name(), StatutCommande.CLOTUREE.name(), null);
        return commande;
    }

    public List<BonCommande> emises() {
        return commandes.findByStatutInOrderByDateCreationDesc(
                List.of(StatutCommande.EMISE, StatutCommande.PARTIELLEMENT_RECEPTIONNEE));
    }
}
