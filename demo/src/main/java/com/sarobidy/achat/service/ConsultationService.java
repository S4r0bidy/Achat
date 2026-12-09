package com.sarobidy.achat.service;

import com.sarobidy.achat.domain.*;
import com.sarobidy.achat.repository.*;
import com.sarobidy.achat.web.form.LigneProformaForm;
import com.sarobidy.achat.web.form.ProformaForm;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

/** Mise en concurrence, pro-formas, score de comparaison et choix justifie. */
@Service
public class ConsultationService {

    private final ConsultationRepository consultations;
    private final ProformaRepository proformas;
    private final DemandeAchatRepository demandes;
    private final FournisseurRepository fournisseurs;
    private final LigneDemandeRepository lignesDemande;
    private final ReferenceService references;
    private final ParametreService parametres;
    private final AuditService audit;

    public ConsultationService(ConsultationRepository consultations, ProformaRepository proformas,
                               DemandeAchatRepository demandes, FournisseurRepository fournisseurs,
                               LigneDemandeRepository lignesDemande, ReferenceService references,
                               ParametreService parametres, AuditService audit) {
        this.consultations = consultations;
        this.proformas = proformas;
        this.demandes = demandes;
        this.fournisseurs = fournisseurs;
        this.lignesDemande = lignesDemande;
        this.references = references;
        this.parametres = parametres;
        this.audit = audit;
    }

    public Consultation charger(Long id) {
        return consultations.findById(id).orElseThrow(() -> new MetierException("Consultation introuvable"));
    }

    public List<Proforma> offres(Long consultationId) {
        return proformas.findByConsultationIdOrderByMontantTtcAsc(consultationId);
    }

    @Transactional
    public Consultation creer(Long demandeId, List<Long> fournisseurIds, String justificationException) {
        DemandeAchat demande = demandes.findById(demandeId)
                .orElseThrow(() -> new MetierException("Demande introuvable"));
        if (demande.getStatut() != StatutDemande.VALIDEE_FINANCE) {
            throw new MetierException("Seule une demande validee Finance peut etre consultee");
        }
        if (!consultations.findByDemandeId(demandeId).isEmpty()) {
            throw new MetierException("Une consultation existe deja pour cette demande");
        }
        int minimum = parametres.entier(Parametre.NB_MIN_FOURNISSEURS);
        List<Fournisseur> retenus = fournisseurIds == null ? List.of() : fournisseurs.findAllById(fournisseurIds).stream()
                .filter(Fournisseur::isActif)
                .toList();
        boolean exception = justificationException != null && !justificationException.isBlank();
        if (retenus.size() < minimum && !exception) {
            throw new MetierException("Au moins " + minimum + " fournisseurs sont requis, ou une exception justifiee");
        }

        Consultation consultation = new Consultation();
        consultation.setReference(references.suivante("CONS", consultations.findAll().stream()
                .map(Consultation::getReference).toList()::contains));
        consultation.setDemande(demande);
        consultation.setAuteur(audit.utilisateurCourant());
        consultation.setFournisseursSollicites(new HashSet<>(retenus));
        consultation.setJustificationException(justificationException);
        consultations.save(consultation);

        demande.setStatut(StatutDemande.EN_CONSULTATION);
        demandes.save(demande);

        audit.historique(TypeDocument.CONSULTATION, consultation.getId(), consultation.getReference(),
                "Creation de la consultation", null, StatutConsultation.OUVERTE.name(),
                exception ? "Exception : " + justificationException : null);
        return consultation;
    }

    @Transactional
    public void ajouterFournisseur(Long consultationId, Long fournisseurId) {
        Consultation consultation = charger(consultationId);
        if (consultation.getStatut() == StatutConsultation.SELECTIONNEE) {
            throw new MetierException("Une consultation selectionnee ne peut plus etre modifiee");
        }
        Fournisseur fournisseur = fournisseurs.findById(fournisseurId)
                .orElseThrow(() -> new MetierException("Fournisseur introuvable"));
        consultation.getFournisseursSollicites().add(fournisseur);
        consultations.save(consultation);
        audit.historique(TypeDocument.CONSULTATION, consultation.getId(), consultation.getReference(),
                "Ajout du fournisseur " + fournisseur.getNom(), null, null, null);
    }

    @Transactional
    public Consultation cloturer(Long consultationId) {
        Consultation consultation = charger(consultationId);
        if (consultation.getStatut() != StatutConsultation.OUVERTE) {
            throw new MetierException("Seule une consultation ouverte peut etre cloturee");
        }
        int minimum = parametres.entier(Parametre.NB_MIN_FOURNISSEURS);
        boolean exception = consultation.getJustificationException() != null
                && !consultation.getJustificationException().isBlank();
        if (consultation.getFournisseursSollicites().size() < minimum && !exception) {
            throw new MetierException("Cloture impossible : moins de " + minimum
                    + " fournisseurs et aucune exception justifiee");
        }
        consultation.setStatut(StatutConsultation.CLOTUREE);
        consultation.setDateCloture(LocalDateTime.now());
        consultations.save(consultation);
        audit.historique(TypeDocument.CONSULTATION, consultation.getId(), consultation.getReference(),
                "Cloture de la consultation", StatutConsultation.OUVERTE.name(),
                StatutConsultation.CLOTUREE.name(), null);
        return consultation;
    }

    @Transactional
    public Proforma enregistrerProforma(Long consultationId, ProformaForm form) {
        Consultation consultation = charger(consultationId);
        if (consultation.getStatut() == StatutConsultation.SELECTIONNEE) {
            throw new MetierException("Une consultation selectionnee ne peut plus recevoir d'offre");
        }
        Fournisseur fournisseur = fournisseurs.findById(form.getFournisseurId())
                .orElseThrow(() -> new MetierException("Fournisseur invalide"));
        boolean sollicite = consultation.getFournisseursSollicites().stream()
                .anyMatch(f -> f.getId().equals(fournisseur.getId()));
        if (!sollicite) {
            throw new MetierException("Ce fournisseur n'a pas ete sollicite dans cette consultation");
        }
        boolean dejaOffre = proformas.findByConsultationId(consultationId).stream()
                .anyMatch(p -> p.getFournisseur().getId().equals(fournisseur.getId()));
        if (dejaOffre) {
            throw new MetierException("Une pro-forma existe deja pour ce fournisseur");
        }
        List<LigneProformaForm> remplies = form.getLignes().stream()
                .filter(l -> l.getQuantite() != null && l.getQuantite().signum() > 0)
                .toList();
        if (remplies.isEmpty()) {
            throw new MetierException("Une pro-forma doit contenir au moins une ligne");
        }

        Proforma proforma = new Proforma();
        proforma.setConsultation(consultation);
        proforma.setFournisseur(fournisseur);
        proforma.setStatut(StatutProforma.SOUMISE);
        proforma.setDelaiLivraisonJours(form.getDelaiLivraisonJours());
        proforma.setDelaiPaiementJours(form.getDelaiPaiementJours());
        proforma.setDateValidite(form.getDateValidite());
        proforma.setConditions(form.getConditions());

        for (LigneProformaForm ligneForm : remplies) {
            LigneDemande ligneDemande = lignesDemande.findById(ligneForm.getLigneDemandeId())
                    .orElseThrow(() -> new MetierException("Ligne de demande invalide"));
            if (!ligneDemande.getDemande().getId().equals(consultation.getDemande().getId())) {
                throw new MetierException("La ligne n'appartient pas a la demande consultee");
            }
            if (ligneForm.getQuantite().compareTo(ligneDemande.getQuantiteAAcheter()) > 0) {
                throw new MetierException("La quantite offerte depasse la quantite a acheter pour "
                        + ligneDemande.getArticle().getDesignation());
            }
            LigneProforma ligne = new LigneProforma();
            ligne.setLigneDemande(ligneDemande);
            ligne.setDesignation(ligneDemande.getArticle().getDesignation());
            ligne.setQuantite(ligneForm.getQuantite());
            ligne.setPrixUnitaire(ligneForm.getPrixUnitaire());
            ligne.setTauxTva(ligneForm.getTauxTva());
            proforma.addLigne(ligne);
        }
        proforma.recalculer();
        proformas.save(proforma);
        audit.historique(TypeDocument.CONSULTATION, consultation.getId(), consultation.getReference(),
                "Pro-forma enregistree : " + fournisseur.getNom(), null, StatutProforma.SOUMISE.name(),
                proforma.getMontantTtc() + " Ar TTC");
        return proforma;
    }

    /**
     * Score de comparaison reproductible : normalisation min/max sur prix, delai de livraison
     * et delai de paiement, ponderation renforcee selon la priorite de la demande.
     */
    @Transactional
    public List<Proforma> comparer(Long consultationId) {
        Consultation consultation = charger(consultationId);
        List<Proforma> offres = proformas.findByConsultationId(consultationId).stream()
                .filter(p -> p.getStatut() == StatutProforma.SOUMISE || p.getStatut() == StatutProforma.RETENUE)
                .toList();
        if (offres.isEmpty()) {
            return List.of();
        }
        BigDecimal prixMin = offres.stream().map(Proforma::getMontantTtc)
                .min(BigDecimal::compareTo).orElse(BigDecimal.ONE);
        int delaiMin = offres.stream().mapToInt(Proforma::getDelaiLivraisonJours).min().orElse(0);
        int paiementMax = offres.stream().mapToInt(Proforma::getDelaiPaiementJours).max().orElse(0);

        double poidsPrix = parametres.decimal(Parametre.POIDS_PRIX).doubleValue();
        double poidsDelai = parametres.decimal(Parametre.POIDS_DELAI).doubleValue();
        double poidsPaiement = parametres.decimal(Parametre.POIDS_PAIEMENT).doubleValue();
        if (consultation.getDemande().getPriorite() == PrioriteDemande.PRIX) {
            poidsPrix *= 1.4;
        } else {
            poidsDelai *= 1.4;
        }
        double total = poidsPrix + poidsDelai + poidsPaiement;
        poidsPrix /= total;
        poidsDelai /= total;
        poidsPaiement /= total;

        for (Proforma offre : offres) {
            double scorePrix = prixMin.doubleValue() / Math.max(offre.getMontantTtc().doubleValue(), 0.01);
            double scoreDelai = offre.getDelaiLivraisonJours() <= 0 ? 1.0
                    : (delaiMin <= 0 ? 1.0 : (double) delaiMin / offre.getDelaiLivraisonJours());
            double scorePaiement = paiementMax <= 0 ? 1.0
                    : (double) offre.getDelaiPaiementJours() / paiementMax;
            double score = 100 * (poidsPrix * scorePrix + poidsDelai * scoreDelai + poidsPaiement * scorePaiement);
            offre.setScore(BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP));
            proformas.save(offre);
        }
        offres = new ArrayList<>(offres);
        offres.sort(Comparator.comparing(Proforma::getScore).reversed());
        audit.historique(TypeDocument.CONSULTATION, consultation.getId(), consultation.getReference(),
                "Comparaison des offres", null, null, offres.size() + " offre(s) evaluee(s)");
        return offres;
    }

    @Transactional
    public Proforma selectionner(Long consultationId, Long proformaId, String justification) {
        Consultation consultation = charger(consultationId);
        if (consultation.getStatut() == StatutConsultation.SELECTIONNEE) {
            throw new MetierException("Un fournisseur est deja selectionne");
        }
        if (justification == null || justification.isBlank()) {
            throw new MetierException("La justification du choix est obligatoire");
        }
        int minimum = parametres.entier(Parametre.NB_MIN_FOURNISSEURS);
        boolean exception = consultation.getJustificationException() != null
                && !consultation.getJustificationException().isBlank();
        if (consultation.getFournisseursSollicites().size() < minimum && !exception) {
            throw new MetierException("Selection impossible : moins de " + minimum + " fournisseurs consultes");
        }
        List<Proforma> classees = comparer(consultationId);
        Proforma choisie = classees.stream().filter(p -> p.getId().equals(proformaId)).findFirst()
                .orElseThrow(() -> new MetierException("Offre introuvable dans cette consultation"));

        List<Proforma> mieuxClassees = classees.stream()
                .filter(p -> p.getScore() != null && choisie.getScore() != null
                        && p.getScore().compareTo(choisie.getScore()) > 0)
                .toList();
        if (!mieuxClassees.isEmpty() && justification.isBlank()) {
            throw new MetierException("Un fournisseur mieux classe existe : l'ecart de classement doit etre explique");
        }

        for (Proforma offre : proformas.findByConsultationId(consultationId)) {
            offre.setRetenue(offre.getId().equals(choisie.getId()));
            if (offre.getId().equals(choisie.getId())) {
                offre.setStatut(StatutProforma.RETENUE);
                offre.setJustificationChoix(justification);
            } else if (offre.getStatut() == StatutProforma.SOUMISE) {
                offre.setStatut(StatutProforma.NON_RETENUE);
            }
            proformas.save(offre);
        }

        consultation.setStatut(StatutConsultation.SELECTIONNEE);
        consultation.setDateCloture(LocalDateTime.now());
        consultations.save(consultation);

        DemandeAchat demande = consultation.getDemande();
        demande.setStatut(StatutDemande.OFFRE_SELECTIONNEE);
        demandes.save(demande);

        String motif = meilleurMessage(mieuxClassees, choisie) + " | Justification : " + justification;
        audit.historique(TypeDocument.CONSULTATION, consultation.getId(), consultation.getReference(),
                "Selection du fournisseur " + choisie.getFournisseur().getNom(), StatutConsultation.OUVERTE.name(),
                StatutConsultation.SELECTIONNEE.name(), motif);
        audit.historique(TypeDocument.DEMANDE, demande.getId(), demande.getReference(),
                "Offre selectionnee, revalidation Finance attendue", StatutDemande.EN_CONSULTATION.name(),
                StatutDemande.OFFRE_SELECTIONNEE.name(), motif);
        return choisie;
    }

    private String meilleurMessage(List<Proforma> mieuxClassees, Proforma choisie) {
        if (mieuxClassees.isEmpty()) {
            return "Offre la mieux classee retenue";
        }
        String noms = mieuxClassees.stream()
                .map(p -> p.getFournisseur().getNom() + " (score " + p.getScore() + ")")
                .reduce((a, b) -> a + ", " + b).orElse("");
        return "Ecart de classement assume : " + noms + " devant " + choisie.getScore();
    }

    public List<Consultation> lister() {
        return consultations.findAllByOrderByDateCreationDesc();
    }

    public List<Consultation> enCours() {
        return consultations.findByStatutOrderByDateCreationDesc(StatutConsultation.OUVERTE);
    }
}
