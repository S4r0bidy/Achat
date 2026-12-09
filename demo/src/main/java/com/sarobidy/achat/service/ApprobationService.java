package com.sarobidy.achat.service;

import com.sarobidy.achat.domain.*;
import com.sarobidy.achat.repository.ApprobationRepository;
import com.sarobidy.achat.repository.DemandeAchatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Circuit d'approbation : niveau deduit du montant, separation createur / approbateur. */
@Service
public class ApprobationService {

    private final ApprobationRepository approbations;
    private final DemandeAchatRepository demandes;
    private final ParametreService parametres;
    private final AuditService audit;

    public ApprobationService(ApprobationRepository approbations, DemandeAchatRepository demandes,
                              ParametreService parametres, AuditService audit) {
        this.approbations = approbations;
        this.demandes = demandes;
        this.parametres = parametres;
        this.audit = audit;
    }

    public static RoleAchat roleDuNiveau(int niveau) {
        return switch (niveau) {
            case 1 -> RoleAchat.APPROBATEUR_N1;
            case 2 -> RoleAchat.APPROBATEUR_N2;
            case 3 -> RoleAchat.APPROBATEUR_N3;
            default -> throw new MetierException("Niveau d'approbation inconnu : " + niveau);
        };
    }

    @Transactional
    public Approbation initier(DemandeAchat demande, BigDecimal montant) {
        int niveau = parametres.niveauApprobation(montant);
        Approbation approbation = new Approbation();
        approbation.setTypeDocument(TypeDocument.DEMANDE);
        approbation.setDocumentId(demande.getId());
        approbation.setReferenceDocument(demande.getReference());
        approbation.setNiveau(niveau);
        approbation.setMontant(montant);
        approbation.setStatut(StatutApprobation.EN_ATTENTE);
        approbations.save(approbation);
        audit.historique(TypeDocument.DEMANDE, demande.getId(), demande.getReference(),
                "Initialisation du circuit d'approbation N" + niveau, demande.getStatut().name(),
                StatutDemande.EN_APPROBATION.name(), "Montant de reference : " + montant + " Ar");
        return approbation;
    }

    @Transactional
    public void decider(Long approbationId, Decision decision, String motif, Utilisateur auteur) {
        Approbation approbation = approbations.findById(approbationId)
                .orElseThrow(() -> new MetierException("Approbation introuvable"));
        if (approbation.getStatut() != StatutApprobation.EN_ATTENTE) {
            throw new MetierException("Cette etape est deja decidee");
        }
        if (!auteur.possede(roleDuNiveau(approbation.getNiveau()))) {
            throw new MetierException("Vous n'etes pas habilite pour le niveau N" + approbation.getNiveau());
        }
        DemandeAchat demande = demandes.findById(approbation.getDocumentId())
                .orElseThrow(() -> new MetierException("Document introuvable"));
        if (demande.getDemandeur().getId().equals(auteur.getId())) {
            throw new MetierException("Le createur d'un document ne peut pas en etre l'approbateur");
        }
        if (decision == Decision.REFUSEE && (motif == null || motif.isBlank())) {
            throw new MetierException("Un rejet exige un motif");
        }

        approbation.setStatut(decision == Decision.ACCEPTEE ? StatutApprobation.APPROUVEE : StatutApprobation.REJETEE);
        approbation.setApprobateur(auteur);
        approbation.setDateDecision(LocalDateTime.now());
        approbation.setMotif(motif);
        approbations.save(approbation);

        StatutDemande ancien = demande.getStatut();
        if (decision == Decision.ACCEPTEE) {
            demande.setStatut(StatutDemande.APPROUVEE);
        } else {
            demande.setStatut(StatutDemande.REJETEE);
            demande.setMotifRejet(motif);
        }
        demandes.save(demande);
        audit.historique(TypeDocument.DEMANDE, demande.getId(), demande.getReference(),
                "Decision d'approbation N" + approbation.getNiveau() + " : " + decision.getLibelle(),
                ancien.name(), demande.getStatut().name(), motif);
        audit.audit("APPROBATION", demande.getReference(), "N" + approbation.getNiveau() + " -> " + decision);
    }

    public List<Approbation> enAttente() {
        return approbations.findByStatutOrderByDateCreationAsc(StatutApprobation.EN_ATTENTE);
    }

    public List<Approbation> enAttentePour(Utilisateur utilisateur) {
        List<Integer> niveaux = new ArrayList<>();
        for (int niveau = 1; niveau <= 3; niveau++) {
            if (utilisateur.possede(roleDuNiveau(niveau))) {
                niveaux.add(niveau);
            }
        }
        if (niveaux.isEmpty()) {
            return List.of();
        }
        return approbations.findByStatutAndNiveauInOrderByDateCreationAsc(StatutApprobation.EN_ATTENTE, niveaux);
    }

    public List<Approbation> pourDocument(Long documentId, TypeDocument type) {
        return approbations.findByTypeDocumentAndDocumentIdOrderByNiveauAsc(type, documentId);
    }

    public Approbation charger(Long id) {
        return approbations.findById(id).orElseThrow(() -> new MetierException("Approbation introuvable"));
    }
}
