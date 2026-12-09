package com.sarobidy.achat.service;

import com.sarobidy.achat.domain.*;
import com.sarobidy.achat.repository.*;
import com.sarobidy.achat.web.form.LigneReceptionForm;
import com.sarobidy.achat.web.form.ReceptionForm;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Reception physique : quantites acceptees, refus, reliquats, surplus et quarantaine. */
@Service
public class ReceptionService {

    private final ReceptionRepository receptions;
    private final BonCommandeRepository commandes;
    private final ReliquatRepository reliquats;
    private final TraitementSurplusRepository surplus;
    private final LigneReceptionRepository lignesReceptions;
    private final ReferenceService references;
    private final StockService stockService;
    private final AuditService audit;

    public ReceptionService(ReceptionRepository receptions, BonCommandeRepository commandes,
                            ReliquatRepository reliquats, TraitementSurplusRepository surplus,
                            LigneReceptionRepository lignesReceptions,                                ReferenceService references, StockService stockService, AuditService audit) {
        this.receptions = receptions;
        this.commandes = commandes;
        this.reliquats = reliquats;
        this.surplus = surplus;
        this.lignesReceptions = lignesReceptions;
        this.references = references;
        this.stockService = stockService;
        this.audit = audit;
    }

    public Reception charger(Long id) {
        return receptions.findById(id).orElseThrow(() -> new MetierException("Reception introuvable"));
    }

    public List<Reception> lister() {
        return receptions.findAllByOrderByDateReceptionDesc();
    }

    public ReceptionForm formulaire(BonCommande commande) {
        ReceptionForm form = new ReceptionForm();
        for (LigneCommande ligne : commande.getLignes()) {
            LigneReceptionForm ligneForm = new LigneReceptionForm();
            ligneForm.setLigneCommandeId(ligne.getId());
            ligneForm.setQuantiteLivree(ligne.getQuantiteRestante());
            ligneForm.setQuantiteRecue(ligne.getQuantiteRestante());
            ligneForm.setQuantiteAcceptee(ligne.getQuantiteRestante());
            ligneForm.setQuantiteRefusee(BigDecimal.ZERO);
            form.getLignes().add(ligneForm);
        }
        return form;
    }

    @Transactional
    public Reception enregistrer(Long commandeId, ReceptionForm form) {
        BonCommande commande = commandes.findById(commandeId)
                .orElseThrow(() -> new MetierException("Bon de commande introuvable"));
        if (commande.getStatut() == StatutCommande.BROUILLON) {
            throw new MetierException("Le bon de commande doit d'abord etre emis");
        }
        if (commande.getStatut() == StatutCommande.CLOTUREE) {
            throw new MetierException("Un bon de commande cloture ne peut plus etre receptionne");
        }
        List<LigneReceptionForm> actives = form.getLignes().stream()
                .filter(l -> l.getQuantiteRecue() != null && l.getQuantiteRecue().signum() > 0)
                .toList();
        if (actives.isEmpty()) {
            throw new MetierException("Aucune quantite recue a enregistrer");
        }

        Reception reception = new Reception();
        reception.setReference(references.suivante("REC", receptions::existsByReference));
        reception.setBonCommande(commande);
        reception.setNumeroBonLivraison(form.getNumeroBonLivraison());
        reception.setDateReception(form.getDateReception());
        reception.setAuteur(audit.utilisateurCourant());

        for (LigneReceptionForm ligneForm : actives) {
            LigneCommande ligneCommande = commande.getLignes().stream()
                    .filter(l -> l.getId().equals(ligneForm.getLigneCommandeId()))
                    .findFirst()
                    .orElseThrow(() -> new MetierException("Ligne de commande invalide"));
            BigDecimal livree = nul(ligneForm.getQuantiteLivree());
            BigDecimal recue = nul(ligneForm.getQuantiteRecue());
            BigDecimal acceptee = negatif(ligneForm.getQuantiteAcceptee());
            BigDecimal refusee = negatif(ligneForm.getQuantiteRefusee());
            if (recue.compareTo(livree) > 0) {
                throw new MetierException("La quantite recue ne peut pas depasser la quantite livree");
            }
            if (acceptee.add(refusee).compareTo(recue) > 0) {
                throw new MetierException("Acceptee + refusee ne peut pas depasser la quantite recue");
            }
            LigneReception ligne = new LigneReception();
            ligne.setLigneCommande(ligneCommande);
            ligne.setQuantiteLivree(livree);
            ligne.setQuantiteRecue(recue);
            ligne.setQuantiteAcceptee(acceptee);
            ligne.setQuantiteRefusee(refusee);
            reception.addLigne(ligne);
        }
        receptions.save(reception);
        audit.historique(TypeDocument.RECEPTION, reception.getId(), reception.getReference(),
                "Saisie de la reception", null, StatutReception.BROUILLON.name(),
                "BL fournisseur : " + form.getNumeroBonLivraison());
        return reception;
    }

    /**
     * Validation idempotente : le stock n'est alimente qu'une seule fois pour une reception.
     * Les surplus partent en quarantaine et les reliquats sont calcules.
     */
    @Transactional
    public Reception valider(Long receptionId) {
        Reception reception = charger(receptionId);
        if (reception.getStatut() != StatutReception.BROUILLON) {
            throw new MetierException("Cette reception est deja validee");
        }
        if (reception.isStockApplique()) {
            throw new MetierException("Le stock a deja ete applique pour cette reception");
        }
        BonCommande commande = reception.getBonCommande();

        for (LigneReception ligne : reception.getLignes()) {
            BigDecimal acceptee = ligne.getQuantiteAcceptee();
            if (acceptee.signum() <= 0) {
                continue;
            }
            LigneCommande ligneCommande = ligne.getLigneCommande();
            Article article = ligneCommande.getArticle();
            BigDecimal restantCommande = ligneCommande.getQuantite().subtract(ligneCommande.getQuantiteRecue());
            if (restantCommande.signum() < 0) {
                restantCommande = BigDecimal.ZERO;
            }
            BigDecimal versStock = acceptee.min(restantCommande);
            BigDecimal surplusQuantite = acceptee.subtract(versStock);

            if (versStock.signum() > 0) {
                stockService.entrerEnStock(article, versStock, TypeDocument.RECEPTION,
                        reception.getReference(), reception.getAuteur());
                ligneCommande.setQuantiteRecue(ligneCommande.getQuantiteRecue().add(versStock));
            }
            if (surplusQuantite.signum() > 0) {
                stockService.entrerEnQuarantaine(article, surplusQuantite, reception.getReference(),
                        reception.getAuteur());
                TraitementSurplus traitement = new TraitementSurplus();
                traitement.setLigneReception(ligne);
                traitement.setQuantite(surplusQuantite);
                traitement.setMode(ModeSurplus.CONSERVE);
                traitement.setStatut(StatutSurplus.EN_ATTENTE);
                traitement.setMotif("Surplus recu au dela de la quantite commandee : double validation requise");
                surplus.save(traitement);
            }
        }
        lignesReceptions.saveAll(reception.getLignes());

        majReliquats(reception);
        majStatutCommande(commande);

        reception.setStatut(StatutReception.VALIDEE);
        reception.setStockApplique(true);
        reception.setDateValidation(LocalDateTime.now());
        receptions.save(reception);

        audit.historique(TypeDocument.RECEPTION, reception.getId(), reception.getReference(),
                "Validation de la reception", StatutReception.BROUILLON.name(), StatutReception.VALIDEE.name(),
                "Stock mis a jour une seule fois");
        return reception;
    }

    private void majReliquats(Reception reception) {
        for (LigneReception ligne : reception.getLignes()) {
            LigneCommande ligneCommande = ligne.getLigneCommande();
            BigDecimal restant = ligneCommande.getQuantite().subtract(ligneCommande.getQuantiteRecue());
            List<Reliquat> ouverts = reliquats.findByLigneCommandeIdAndStatut(ligneCommande.getId(),
                    StatutReliquat.OUVERT);
            if (restant.signum() > 0) {
                Reliquat reliquat = ouverts.isEmpty() ? new Reliquat() : ouverts.get(0);
                reliquat.setBonCommande(reception.getBonCommande());
                reliquat.setLigneCommande(ligneCommande);
                reliquat.setReception(reception);
                reliquat.setQuantiteRestante(restant);
                reliquat.setDateLivraisonPrevue(reception.getDateReception().plusDays(
                        reception.getBonCommande().getDelaiLivraisonJours()));
                reliquat.setStatut(StatutReliquat.OUVERT);
                reliquats.save(reliquat);
            } else {
                for (Reliquat ouvert : ouverts) {
                    ouvert.setQuantiteRestante(BigDecimal.ZERO);
                    ouvert.setStatut(StatutReliquat.SOLDE);
                    reliquats.save(ouvert);
                }
            }
        }
    }

    private void majStatutCommande(BonCommande commande) {
        boolean complete = commande.getLignes().stream()
                .allMatch(l -> l.getQuantiteRecue().compareTo(l.getQuantite()) >= 0);
        boolean demarree = commande.getLignes().stream()
                .anyMatch(l -> l.getQuantiteRecue().signum() > 0);
        if (complete) {
            commande.setStatut(StatutCommande.RECEPTIONNEE);
        } else if (demarree) {
            commande.setStatut(StatutCommande.PARTIELLEMENT_RECEPTIONNEE);
        }
        commandes.save(commande);
    }

    // ---- Gestion des surplus ----

    public List<TraitementSurplus> surplusEnAttente() {
        return surplus.findByStatutOrderByDateCreationDesc(StatutSurplus.EN_ATTENTE);
    }

    public TraitementSurplus chargerSurplus(Long id) {
        return surplus.findById(id).orElseThrow(() -> new MetierException("Surplus introuvable"));
    }

    @Transactional
    public void validerSurplusAcheteur(Long surplusId, String motif) {
        TraitementSurplus traitement = chargerSurplus(surplusId);
        if (traitement.getStatut() != StatutSurplus.EN_ATTENTE) {
            throw new MetierException("Ce surplus n'est plus en attente");
        }
        Utilisateur auteur = audit.utilisateurCourant();
        if (!auteur.possede(RoleAchat.ACHETEUR)) {
            throw new MetierException("Validation reservee a l'Acheteur");
        }
        traitement.setValidationAcheteur(true);
        traitement.setAuteurAcheteur(auteur);
        traitement.setMotif(ajouterMotif(traitement.getMotif(), motif));
        marquerApprouveSiComplet(traitement);
        surplus.save(traitement);
        audit.historique(TypeDocument.SURPLUS, traitement.getId(), "SURP-" + traitement.getId(),
                "Validation Acheteur du surplus", null, traitement.getStatut().name(), motif);
    }

    @Transactional
    public void validerSurplusFinance(Long surplusId, String motif) {
        TraitementSurplus traitement = chargerSurplus(surplusId);
        if (traitement.getStatut() != StatutSurplus.EN_ATTENTE) {
            throw new MetierException("Ce surplus n'est plus en attente");
        }
        Utilisateur auteur = audit.utilisateurCourant();
        if (!auteur.possede(RoleAchat.FINANCE)) {
            throw new MetierException("Validation reservee a la Finance");
        }
        traitement.setValidationFinance(true);
        traitement.setAuteurFinance(auteur);
        traitement.setMotif(ajouterMotif(traitement.getMotif(), motif));
        marquerApprouveSiComplet(traitement);
        surplus.save(traitement);
        audit.historique(TypeDocument.SURPLUS, traitement.getId(), "SURP-" + traitement.getId(),
                "Validation Finance du surplus", null, traitement.getStatut().name(), motif);
    }

    private void marquerApprouveSiComplet(TraitementSurplus traitement) {
        if (traitement.isDoublementValide()) {
            traitement.setStatut(StatutSurplus.APPROUVE);
        }
    }

    @Transactional
    public void mettreADisposition(Long surplusId) {
        TraitementSurplus traitement = chargerSurplus(surplusId);
        if (traitement.getStatut() != StatutSurplus.APPROUVE) {
            throw new MetierException("Le surplus doit recevoir les deux validations avant mise a disposition");
        }
        Utilisateur auteur = audit.utilisateurCourant();
        if (!auteur.possede(RoleAchat.MAGASINIER) && !auteur.possede(RoleAchat.ADMIN)) {
            throw new MetierException("Mise a disposition reservee au Magasinier");
        }
        Article article = traitement.getLigneReception().getLigneCommande().getArticle();
        stockService.transfererDepuisQuarantaine(article, traitement.getQuantite(),
                "SURP-" + traitement.getId(), auteur);
        traitement.setStatut(StatutSurplus.MIS_A_DISPOSITION);
        surplus.save(traitement);
        audit.historique(TypeDocument.SURPLUS, traitement.getId(), "SURP-" + traitement.getId(),
                "Mise a disposition du surplus", StatutSurplus.APPROUVE.name(),
                StatutSurplus.MIS_A_DISPOSITION.name(), "Transfert de quarantaine vers stock disponible");
    }

    @Transactional
    public void retournerSurplus(Long surplusId, String motif) {
        TraitementSurplus traitement = chargerSurplus(surplusId);
        if (traitement.getStatut() == StatutSurplus.RETOURNE
                || traitement.getStatut() == StatutSurplus.MIS_A_DISPOSITION) {
            throw new MetierException("Ce surplus est deja traite");
        }
        if (motif == null || motif.isBlank()) {
            throw new MetierException("Le motif du retour fournisseur est obligatoire");
        }
        Article article = traitement.getLigneReception().getLigneCommande().getArticle();
        stockService.retourFournisseur(article, traitement.getQuantite(), "SURP-" + traitement.getId(),
                audit.utilisateurCourant());
        traitement.setMode(ModeSurplus.RETOURNE);
        traitement.setStatut(StatutSurplus.RETOURNE);
        traitement.setMotif(ajouterMotif(traitement.getMotif(), motif));
        surplus.save(traitement);
        audit.historique(TypeDocument.SURPLUS, traitement.getId(), "SURP-" + traitement.getId(),
                "Retour du surplus au fournisseur", null, StatutSurplus.RETOURNE.name(), motif);
    }

    private String ajouterMotif(String existant, String ajout) {
        if (ajout == null || ajout.isBlank()) {
            return existant;
        }
        return existant == null ? ajout : existant + " | " + ajout;
    }

    private static BigDecimal nul(BigDecimal valeur) {
        return valeur == null ? BigDecimal.ZERO : valeur;
    }

    private static BigDecimal negatif(BigDecimal valeur) {
        if (valeur == null || valeur.signum() < 0) {
            return BigDecimal.ZERO;
        }
        return valeur;
    }
}
