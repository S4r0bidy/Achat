package com.sarobidy.achat.service;

import com.sarobidy.achat.domain.*;
import com.sarobidy.achat.repository.FactureRepository;
import com.sarobidy.achat.repository.PaiementRepository;
import com.sarobidy.achat.web.form.PaiementForm;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Paiements partiels et affectations multi-factures. */
@Service
public class PaiementService {

    private final PaiementRepository paiements;
    private final FactureRepository factures;
    private final FactureService facturesService;
    private final ReferenceService references;
    private final AuditService audit;

    public PaiementService(PaiementRepository paiements, FactureRepository factures,
                           FactureService facturesService, ReferenceService references, AuditService audit) {
        this.paiements = paiements;
        this.factures = factures;
        this.facturesService = facturesService;
        this.references = references;
        this.audit = audit;
    }

    public Paiement charger(Long id) {
        return paiements.findById(id).orElseThrow(() -> new MetierException("Paiement introuvable"));
    }

    public List<Paiement> lister() {
        return paiements.findAllByOrderByDateCreationDesc();
    }

    @Transactional
    public Paiement creer(PaiementForm form) {
        if (form.getMontant() == null || form.getMontant().signum() <= 0) {
            throw new MetierException("Le montant du paiement doit etre positif");
        }
        Paiement paiement = new Paiement();
        paiement.setReference(references.suivante("PAY", paiements::existsByReference));
        paiement.setMontant(form.getMontant());
        paiement.setDatePaiement(form.getDatePaiement());
        paiement.setMoyen(form.getMoyen());
        paiement.setReferenceBancaire(form.getReferenceBancaire());
        paiement.setAuteur(audit.utilisateurCourant());
        paiements.save(paiement);
        audit.historique(TypeDocument.PAIEMENT, paiement.getId(), paiement.getReference(),
                "Creation du paiement", null, null, form.getMontant() + " Ar");
        return paiement;
    }

    @Transactional
    public Paiement affecter(Long paiementId, Long factureId, BigDecimal montant) {
        Paiement paiement = charger(paiementId);
        Facture facture = factures.findById(factureId)
                .orElseThrow(() -> new MetierException("Facture introuvable"));
        if (montant == null || montant.signum() <= 0) {
            throw new MetierException("Le montant affecte doit etre positif");
        }
        if (facture.getStatut() != StatutFacture.VALIDEE) {
            throw new MetierException("Seule une facture validee et non bloquee peut etre payee");
        }
        if (montant.compareTo(paiement.getMontantDisponible()) > 0) {
            throw new MetierException("Le montant affecte depasse le disponible du paiement ("
                    + paiement.getMontantDisponible() + " Ar)");
        }
        BigDecimal reste = facturesService.resteDu(facture);
        if (montant.compareTo(reste) > 0) {
            throw new MetierException("Le montant affecte depasse le reste du de la facture (" + reste + " Ar)");
        }
        AffectationPaiement affectation = new AffectationPaiement();
        affectation.setFacture(facture);
        affectation.setMontant(montant);
        affectation.setDateAffectation(LocalDateTime.now());
        paiement.addAffectation(affectation);
        paiements.save(paiement);
        audit.historique(TypeDocument.PAIEMENT, paiement.getId(), paiement.getReference(),
                "Affectation a la facture " + facture.getReference(), null, null, montant + " Ar");
        audit.historique(TypeDocument.FACTURE, facture.getId(), facture.getReference(),
                "Paiement affecte", null, facturesService.statutPaiement(facture), montant + " Ar");
        return paiement;
    }

    public List<Facture> facturesPayables() {
        return factures.findAllByOrderByDateCreationDesc().stream()
                .filter(f -> f.getStatut() == StatutFacture.VALIDEE && facturesService.resteDu(f).signum() > 0)
                .toList();
    }
}
