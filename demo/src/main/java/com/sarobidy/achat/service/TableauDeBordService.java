package com.sarobidy.achat.service;

import com.sarobidy.achat.domain.*;
import com.sarobidy.achat.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/** Indicateurs calcules a partir des donnees persistees, sans appel aux services metier. */
@Service
public class TableauDeBordService {

    private final DemandeAchatRepository demandes;
    private final ConsultationRepository consultations;
    private final ProformaRepository proformas;
    private final ApprobationRepository approbations;
    private final BonCommandeRepository commandes;
    private final ReceptionRepository receptions;
    private final ReliquatRepository reliquats;
    private final TraitementSurplusRepository surplus;
    private final FactureRepository factures;
    private final AffectationPaiementRepository affectations;

    public TableauDeBordService(DemandeAchatRepository demandes, ConsultationRepository consultations,
                                ProformaRepository proformas, ApprobationRepository approbations,
                                BonCommandeRepository commandes, ReceptionRepository receptions,
                                ReliquatRepository reliquats, TraitementSurplusRepository surplus,
                                FactureRepository factures, AffectationPaiementRepository affectations) {
        this.demandes = demandes;
        this.consultations = consultations;
        this.proformas = proformas;
        this.approbations = approbations;
        this.commandes = commandes;
        this.receptions = receptions;
        this.reliquats = reliquats;
        this.surplus = surplus;
        this.factures = factures;
        this.affectations = affectations;
    }

    public Map<String, Object> indicateurs(Utilisateur utilisateur) {
        Map<String, Object> indicateurs = new LinkedHashMap<>();

        indicateurs.put("demandesBrouillon", demandes.countByStatut(StatutDemande.BROUILLON));
        indicateurs.put("demandesSoumises", demandes.countByStatutIn(java.util.List.of(
                StatutDemande.SOUMISE, StatutDemande.EN_VALIDATION_FINANCIERE,
                StatutDemande.VALIDEE_FINANCE, StatutDemande.EN_CONSULTATION)));
        indicateurs.put("demandesEnAttente", demandes.countByStatutIn(java.util.List.of(
                StatutDemande.EN_VALIDATION_FINANCIERE, StatutDemande.OFFRE_SELECTIONNEE,
                StatutDemande.EN_APPROBATION)));
        indicateurs.put("demandesRejetees", demandes.countByStatut(StatutDemande.REJETEE));
        indicateurs.put("demandesSatisfaitesStock", demandes.countByStatut(StatutDemande.CLOTUREE));
        indicateurs.put("consultationsEnCours", consultations.countByStatut(StatutConsultation.OUVERTE));
        indicateurs.put("proformasAnalyser", proformas.countByStatut(StatutProforma.SOUMISE));
        indicateurs.put("approbationsEnAttente", approbations.countByStatut(StatutApprobation.EN_ATTENTE));
        indicateurs.put("mesApprobations", approbations.countByStatutAndNiveauIn(StatutApprobation.EN_ATTENTE,
                niveauxDe(utilisateur)));
        indicateurs.put("commandesEnCours", commandes.countByStatutIn(java.util.List.of(
                StatutCommande.EMISE, StatutCommande.PARTIELLEMENT_RECEPTIONNEE)));
        indicateurs.put("receptionsAttendues", commandes.countByStatutIn(java.util.List.of(
                StatutCommande.EMISE, StatutCommande.PARTIELLEMENT_RECEPTIONNEE)));
        indicateurs.put("reliquatsOuverts", reliquats.countByStatut(StatutReliquat.OUVERT));
        indicateurs.put("surplusEnQuarantaine", surplus.countByStatut(StatutSurplus.EN_ATTENTE)
                + surplus.countByStatut(StatutSurplus.APPROUVE));
        indicateurs.put("facturesBloquees", factures.countByStatut(StatutFacture.BLOQUEE));
        indicateurs.put("facturesAValider", factures.countByStatut(StatutFacture.SAISIE));

        BigDecimal totalDu = BigDecimal.ZERO;
        long partiellementPayees = 0;
        long soldees = 0;
        long aPayer = 0;
        long enRetard = 0;
        for (Facture facture : factures.findAllByOrderByDateCreationDesc()) {
            BigDecimal paye = affectations.sommeAffectee(facture.getId());
            if (paye == null) {
                paye = BigDecimal.ZERO;
            }
            if (facture.getStatut() == StatutFacture.VALIDEE) {
                if (facture.getDateEcheance().isBefore(java.time.LocalDate.now())) {
                    enRetard++;
                }
                if (paye.signum() <= 0) {
                    aPayer++;
                } else if (paye.compareTo(facture.getMontantTtc()) < 0) {
                    partiellementPayees++;
                } else {
                    soldees++;
                }
                BigDecimal reste = facture.getMontantTtc().subtract(paye);
                if (reste.signum() > 0) {
                    totalDu = totalDu.add(reste);
                }
            }
        }
        indicateurs.put("facturesAPayer", aPayer);
        indicateurs.put("facturesPartielles", partiellementPayees);
        indicateurs.put("facturesSoldees", soldees);
        indicateurs.put("echeancesDepassees", enRetard);
        indicateurs.put("montantRestantDu", totalDu);
        return indicateurs;
    }

    private java.util.List<Integer> niveauxDe(Utilisateur utilisateur) {
        java.util.List<Integer> niveaux = new java.util.ArrayList<>();
        if (utilisateur.possede(RoleAchat.APPROBATEUR_N1)) {
            niveaux.add(1);
        }
        if (utilisateur.possede(RoleAchat.APPROBATEUR_N2)) {
            niveaux.add(2);
        }
        if (utilisateur.possede(RoleAchat.APPROBATEUR_N3)) {
            niveaux.add(3);
        }
        return niveaux.isEmpty() ? java.util.List.of(-1) : niveaux;
    }
}
