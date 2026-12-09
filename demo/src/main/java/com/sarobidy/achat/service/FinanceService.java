package com.sarobidy.achat.service;

import com.sarobidy.achat.domain.*;
import com.sarobidy.achat.repository.ConsultationRepository;
import com.sarobidy.achat.repository.DemandeAchatRepository;
import com.sarobidy.achat.repository.ProformaRepository;
import com.sarobidy.achat.repository.ValidationFinanciereRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/** Controle budgetaire : decision Finance initiale et revalidation apres selection. */
@Service
public class FinanceService {

    private final ValidationFinanciereRepository validations;
    private final DemandeAchatRepository demandes;
    private final ProformaRepository proformas;
    private final ConsultationRepository consultations;
    private final ApprobationService approbations;
    private final DemandeService demandesService;
    private final AuditService audit;
    private final ParametreService parametres;

    public FinanceService(ValidationFinanciereRepository validations, DemandeAchatRepository demandes,
                          ProformaRepository proformas, ConsultationRepository consultations,
                          ApprobationService approbations, DemandeService demandesService, AuditService audit,
                          ParametreService parametres) {
        this.validations = validations;
        this.demandes = demandes;
        this.proformas = proformas;
        this.consultations = consultations;
        this.approbations = approbations;
        this.demandesService = demandesService;
        this.audit = audit;
        this.parametres = parametres;
    }

    public Proforma offreRetenue(DemandeAchat demande) {
        return consultations.findByDemandeId(demande.getId()).stream()
                .findFirst()
                .map(consultation -> proformas.findByConsultationId(consultation.getId()).stream()
                        .filter(Proforma::isRetenue)
                        .findFirst()
                        .orElse(null))
                .orElse(null);
    }

    @Transactional
    public ValidationFinanciere decider(Long demandeId, Decision decision, String motif, Utilisateur auteur) {
        DemandeAchat demande = demandes.findById(demandeId)
                .orElseThrow(() -> new MetierException("Demande introuvable"));
        TypeValidationFinance type;
        BigDecimal montant;
        if (demande.getStatut() == StatutDemande.EN_VALIDATION_FINANCIERE) {
            type = TypeValidationFinance.INITIALE;
            montant = demandesService.montantAchatRestant(demande);
        } else if (demande.getStatut() == StatutDemande.OFFRE_SELECTIONNEE) {
            Proforma retenue = offreRetenue(demande);
            if (retenue == null) {
                throw new MetierException("Aucune offre retenue a revalider");
            }
            type = TypeValidationFinance.REVALIDATION;
            montant = retenue.getMontantTtc();
        } else {
            throw new MetierException("Cette demande n'est pas en attente de decision Finance");
        }
        if (demande.getDemandeur().getId().equals(auteur.getId())) {
            throw new MetierException("Le createur d'un document ne peut pas decider a sa place");
        }
        if (decision == Decision.REFUSEE && (motif == null || motif.isBlank())) {
            throw new MetierException("Un refus Finance exige un motif");
        }

        ValidationFinanciere validation = new ValidationFinanciere();
        validation.setDemande(demande);
        validation.setType(type);
        validation.setDecision(decision);
        validation.setMontantControle(montant);
        validation.setMotif(motif);
        validation.setAuteur(auteur);
        validations.save(validation);

        StatutDemande ancien = demande.getStatut();
        if (decision == Decision.REFUSEE) {
            demande.setStatut(StatutDemande.REJETEE);
            demande.setMotifRejet(motif);
        } else if (type == TypeValidationFinance.INITIALE) {
            demande.setStatut(StatutDemande.VALIDEE_FINANCE);
        } else {
            demande.setStatut(StatutDemande.EN_APPROBATION);
        }
        demandes.save(demande);
        audit.historique(TypeDocument.DEMANDE, demande.getId(), demande.getReference(),
                type.getLibelle() + " : " + decision.getLibelle(), ancien.name(), demande.getStatut().name(), motif);
        audit.audit("DECISION_FINANCE", demande.getReference(), type + " -> " + decision);

        if (decision == Decision.ACCEPTEE && type == TypeValidationFinance.REVALIDATION) {
            approbations.initier(demande, montant);
        }
        return validation;
    }

    public List<ValidationFinanciere> historique(Long demandeId) {
        return validations.findByDemandeIdOrderByDateDecisionDesc(demandeId);
    }

    public List<DemandeAchat> aControler() {
        return demandes.findByStatutInOrderByDateCreationDesc(
                List.of(StatutDemande.EN_VALIDATION_FINANCIERE, StatutDemande.OFFRE_SELECTIONNEE));
    }

    public BigDecimal seuilSimplifie() {
        return parametres.decimal(Parametre.SEUIL_CIRCUIT_SIMPLIFIE);
    }
}
