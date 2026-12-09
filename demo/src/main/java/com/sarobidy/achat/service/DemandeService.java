package com.sarobidy.achat.service;

import com.sarobidy.achat.domain.*;
import com.sarobidy.achat.repository.*;
import com.sarobidy.achat.web.form.DemandeForm;
import com.sarobidy.achat.web.form.LigneDemandeForm;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;

/** Cycle de vie d'une demande d'achat, de la creation a la cloture. */
@Service
public class DemandeService {

    private static final EnumSet<StatutDemande> ANNULABLES = EnumSet.of(
            StatutDemande.BROUILLON, StatutDemande.SOUMISE, StatutDemande.EN_VALIDATION_FINANCIERE,
            StatutDemande.VALIDEE_FINANCE, StatutDemande.REJETEE);

    private final DemandeAchatRepository demandes;
    private final ArticleRepository articles;
    private final UniteMesureRepository unites;
    private final ServiceDemandeurRepository services;
    private final ReferenceService references;
    private final StockService stockService;
    private final AuditService audit;
    private final ParametreService parametres;

    public DemandeService(DemandeAchatRepository demandes, ArticleRepository articles, UniteMesureRepository unites,
                          ServiceDemandeurRepository services, ReferenceService references, StockService stockService,
                          AuditService audit, ParametreService parametres) {
        this.demandes = demandes;
        this.articles = articles;
        this.unites = unites;
        this.services = services;
        this.references = references;
        this.stockService = stockService;
        this.audit = audit;
        this.parametres = parametres;
    }

    public DemandeAchat charger(Long id) {
        return demandes.findById(id).orElseThrow(() -> new MetierException("Demande introuvable"));
    }

    @Transactional
    public DemandeAchat creer(Utilisateur demandeur, DemandeForm form) {
        if (form.getBesoin() == null || form.getBesoin().isBlank()) {
            throw new MetierException("Le besoin est obligatoire");
        }
        if (form.getServiceId() == null) {
            throw new MetierException("Le service demandeur est obligatoire");
        }
        ServiceDemandeur service = services.findById(form.getServiceId())
                .orElseThrow(() -> new MetierException("Service invalide"));
        List<LigneDemandeForm> remplies = form.getLignes().stream().filter(LigneDemandeForm::remplie).toList();
        if (remplies.isEmpty()) {
            throw new MetierException("La demande doit contenir au moins une ligne valide");
        }

        DemandeAchat demande = new DemandeAchat();
        demande.setReference(references.suivante("DA", demandes::existsByReference));
        demande.setDemandeur(demandeur);
        demande.setBesoin(form.getBesoin());
        demande.setJustification(form.getJustification());
        demande.setService(service);
        demande.setDateSouhaitee(form.getDateSouhaitee());
        demande.setPriorite(form.getPriorite());
        demande.setStatut(StatutDemande.BROUILLON);

        for (LigneDemandeForm ligneForm : remplies) {
            demande.addLigne(construireLigne(ligneForm));
        }
        demande.setMontantEstime(calculerMontant(demande));
        demandes.save(demande);
        audit.historique(TypeDocument.DEMANDE, demande.getId(), demande.getReference(), "Creation de la demande",
                null, StatutDemande.BROUILLON.name(), null);
        return demande;
    }

    private LigneDemande construireLigne(LigneDemandeForm ligneForm) {
        Article article = articles.findById(ligneForm.getArticleId())
                .orElseThrow(() -> new MetierException("Article invalide"));
        if (!article.isActif()) {
            throw new MetierException("L'article " + article.getDesignation() + " est inactif");
        }
        LigneDemande ligne = new LigneDemande();
        ligne.setArticle(article);
        ligne.setDescription(ligneForm.getDescription());
        ligne.setQuantite(ligneForm.getQuantite());
        ligne.setUnite(article.getUnite());
        if (ligneForm.getUniteId() != null) {
            ligne.setUnite(unites.findById(ligneForm.getUniteId()).orElse(article.getUnite()));
        }
        ligne.setPrixEstime(ligneForm.getPrixEstime() != null && ligneForm.getPrixEstime().signum() > 0
                ? ligneForm.getPrixEstime() : article.getPrixReference());
        return ligne;
    }

    @Transactional
    public void ajouterLigne(Long demandeId, LigneDemandeForm ligneForm) {
        DemandeAchat demande = charger(demandeId);
        verifierBrouillon(demande);
        if (!ligneForm.remplie()) {
            throw new MetierException("La ligne est incomplete");
        }
        demande.addLigne(construireLigne(ligneForm));
        demande.setMontantEstime(calculerMontant(demande));
        demandes.save(demande);
        audit.historique(TypeDocument.DEMANDE, demande.getId(), demande.getReference(),
                "Ajout d'une ligne", null, null, null);
    }

    @Transactional
    public void supprimerLigne(Long demandeId, Long ligneId) {
        DemandeAchat demande = charger(demandeId);
        verifierBrouillon(demande);
        if (demande.getLignes().size() <= 1) {
            throw new MetierException("La demande doit conserver au moins une ligne");
        }
        boolean retire = demande.getLignes().removeIf(l -> l.getId().equals(ligneId));
        if (!retire) {
            throw new MetierException("Ligne introuvable");
        }
        demande.setMontantEstime(calculerMontant(demande));
        demandes.save(demande);
        audit.historique(TypeDocument.DEMANDE, demande.getId(), demande.getReference(),
                "Suppression d'une ligne", null, null, null);
    }

    private void verifierBrouillon(DemandeAchat demande) {
        if (demande.getStatut() != StatutDemande.BROUILLON) {
            throw new MetierException("Seule une demande en brouillon peut etre modifiee");
        }
    }

    public BigDecimal calculerMontant(DemandeAchat demande) {
        return demande.getLignes().stream()
                .map(l -> l.getPrixEstime().multiply(l.getQuantite()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal montantAchatRestant(DemandeAchat demande) {
        return demande.getLignes().stream()
                .map(l -> l.getPrixEstime().multiply(l.getQuantiteAAcheter()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Soumission : analyse de stock automatique, sortie de stock tracee pour les quantites
     * couvertes, orientation du reste vers le circuit financier ou vers la cloture.
     */
    @Transactional
    public DemandeAchat soumettre(Long demandeId) {
        DemandeAchat demande = charger(demandeId);
        if (demande.getStatut() != StatutDemande.BROUILLON) {
            throw new MetierException("Seule une demande en brouillon peut etre soumise");
        }
        if (demande.getLignes().isEmpty()) {
            throw new MetierException("Une demande sans ligne ne peut pas etre soumise");
        }
        LocalDateTime maintenant = LocalDateTime.now();
        demande.setDateSoumission(maintenant);

        for (LigneDemande ligne : demande.getLignes()) {
            if (!demande.isStockAnalyse() && ligne.getQuantiteSatisfaiteStock().signum() == 0
                    && ligne.getArticle().getStockDisponible().signum() > 0) {
                BigDecimal couverture = ligne.getArticle().getStockDisponible().min(ligne.getQuantite());
                stockService.sortirPourDemande(ligne.getArticle(), couverture, demande.getReference(),
                        demande.getDemandeur());
                ligne.setQuantiteSatisfaiteStock(couverture);
            }
        }
        demande.setStockAnalyse(true);

        BigDecimal montantAchat = montantAchatRestant(demande);
        StatutDemande ancien = demande.getStatut();
        if (montantAchat.signum() <= 0) {
            demande.setStatut(StatutDemande.CLOTUREE);
            demande.setDateCloture(maintenant);
        } else if (parametres.validationFinanceRequise(montantAchat)) {
            demande.setStatut(StatutDemande.EN_VALIDATION_FINANCIERE);
        } else {
            demande.setStatut(StatutDemande.VALIDEE_FINANCE);
        }
        demandes.save(demande);
        audit.historique(TypeDocument.DEMANDE, demande.getId(), demande.getReference(),
                "Soumission et analyse de stock", ancien.name(), demande.getStatut().name(),
                montantAchat.signum() == 0 ? "Besoin integrement couvert par le stock" : "Montant restant a acheter");
        return demande;
    }

    @Transactional
    public void annuler(Long demandeId, String motif) {
        DemandeAchat demande = charger(demandeId);
        if (!ANNULABLES.contains(demande.getStatut())) {
            throw new MetierException("Cette demande ne peut plus etre annulee");
        }
        if (motif == null || motif.isBlank()) {
            throw new MetierException("Le motif d'annulation est obligatoire");
        }
        for (LigneDemande ligne : demande.getLignes()) {
            if (ligne.getQuantiteSatisfaiteStock().signum() > 0) {
                stockService.entrerEnStock(ligne.getArticle(), ligne.getQuantiteSatisfaiteStock(),
                        TypeDocument.DEMANDE, demande.getReference(), demande.getDemandeur());
                ligne.setQuantiteSatisfaiteStock(BigDecimal.ZERO);
            }
        }
        StatutDemande ancien = demande.getStatut();
        demande.setStatut(StatutDemande.ANNULEE);
        demande.setDateCloture(LocalDateTime.now());
        demandes.save(demande);
        audit.historique(TypeDocument.DEMANDE, demande.getId(), demande.getReference(),
                "Annulation", ancien.name(), StatutDemande.ANNULEE.name(), motif);
    }

    public List<DemandeAchat> lister() {
        return demandes.findAllByOrderByDateCreationDesc();
    }

    public List<DemandeAchat> listerPour(Utilisateur utilisateur) {
        if (utilisateur.possede(RoleAchat.DEMANDEUR) && utilisateur.getRoles().size() == 1) {
            return demandes.findByDemandeurIdOrderByDateCreationDesc(utilisateur.getId());
        }
        return demandes.findAllByOrderByDateCreationDesc();
    }

    public List<DemandeAchat> parStatuts(StatutDemande... statuts) {
        return demandes.findByStatutInOrderByDateCreationDesc(List.of(statuts));
    }

    public long compter(StatutDemande... statuts) {
        return demandes.countByStatutIn(List.of(statuts));
    }
}
