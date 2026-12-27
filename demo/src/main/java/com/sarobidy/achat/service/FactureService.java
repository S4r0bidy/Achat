package com.sarobidy.achat.service;

import com.sarobidy.achat.domain.*;
import com.sarobidy.achat.repository.*;
import com.sarobidy.achat.web.form.FactureForm;
import com.sarobidy.achat.web.form.LigneFactureForm;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Facture fournisseur, anti-doublon et rapprochement commande / reception / facture. */
@Service
public class FactureService {

    private final FactureRepository factures;
    private final BonCommandeRepository commandes;
    private final FournisseurRepository fournisseurs;
    private final RapprochementRepository rapprochements;
    private final AffectationPaiementRepository affectations;
    private final ReferenceService references;
    private final ParametreService parametres;
    private final AuditService audit;

    public FactureService(FactureRepository factures, BonCommandeRepository commandes,
                          FournisseurRepository fournisseurs, RapprochementRepository rapprochements,
                          AffectationPaiementRepository affectations, ReferenceService references,
                          ParametreService parametres, AuditService audit) {
        this.factures = factures;
        this.commandes = commandes;
        this.fournisseurs = fournisseurs;
        this.rapprochements = rapprochements;
        this.affectations = affectations;
        this.references = references;
        this.parametres = parametres;
        this.audit = audit;
    }

    public Facture charger(Long id) {
        return factures.findById(id).orElseThrow(() -> new MetierException("Facture introuvable"));
    }

    public List<Facture> lister() {
        return factures.findAllByOrderByDateCreationDesc();
    }

    public FactureForm formulaire(BonCommande commande) {
        FactureForm form = new FactureForm();
        form.setCommandeId(commande.getId());
        form.setFournisseurId(commande.getFournisseur().getId());
        form.setDateEcheance(java.time.LocalDate.now().plusDays(commande.getDelaiPaiementJours()));
        for (LigneCommande ligne : commande.getLignes()) {
            LigneFactureForm ligneForm = new LigneFactureForm();
            ligneForm.setLigneCommandeId(ligne.getId());
            ligneForm.setDesignation(ligne.getDesignation());
            BigDecimal reste = ligne.getQuantiteRecue().subtract(ligne.getQuantiteFacturee());
            ligneForm.setQuantite(reste.signum() > 0 ? reste : BigDecimal.ZERO);
            ligneForm.setPrixUnitaire(ligne.getPrixUnitaire());
            ligneForm.setTauxTva(ligne.getTauxTva());
            form.getLignes().add(ligneForm);
        }
        return form;
    }

    @Transactional
    public Facture saisir(FactureForm form) {
        if (form.getNumeroFournisseur() == null || form.getNumeroFournisseur().isBlank()) {
            throw new MetierException("Le numero de facture fournisseur est obligatoire");
        }
        Fournisseur fournisseur = fournisseurs.findById(form.getFournisseurId())
                .orElseThrow(() -> new MetierException("Fournisseur invalide"));
        if (factures.existsByFournisseurIdAndNumeroFournisseurIgnoreCase(fournisseur.getId(),
                form.getNumeroFournisseur())) {
            throw new MetierException("Facture en doublon : ce numero existe deja pour ce fournisseur");
        }
        BonCommande commande = commandes.findById(form.getCommandeId())
                .orElseThrow(() -> new MetierException("Bon de commande invalide"));
        if (!commande.getFournisseur().getId().equals(fournisseur.getId())) {
            throw new MetierException("Le fournisseur de la facture ne correspond pas au bon de commande");
        }
        List<LigneFactureForm> remplies = form.getLignes().stream()
                .filter(l -> l.getQuantite() != null && l.getQuantite().signum() > 0)
                .toList();
        if (remplies.isEmpty()) {
            throw new MetierException("Une facture doit contenir au moins une ligne");
        }

        Facture facture = new Facture();
        facture.setReference(references.suivante("FAC", factures::existsByReference));
        facture.setFournisseur(fournisseur);
        facture.setNumeroFournisseur(form.getNumeroFournisseur().trim());
        facture.setBonCommande(commande);
        facture.setDateFacture(form.getDateFacture());
        facture.setDateEcheance(form.getDateEcheance());

        for (LigneFactureForm ligneForm : remplies) {
            LigneCommande ligneCommande = commande.getLignes().stream()
                    .filter(l -> l.getId().equals(ligneForm.getLigneCommandeId()))
                    .findFirst()
                    .orElseThrow(() -> new MetierException("Ligne de commande invalide"));
            LigneFacture ligne = new LigneFacture();
            ligne.setLigneCommande(ligneCommande);
            ligne.setDesignation(ligneCommande.getDesignation());
            ligne.setQuantite(ligneForm.getQuantite());
            ligne.setPrixUnitaire(ligneForm.getPrixUnitaire());
            ligne.setTauxTva(ligneForm.getTauxTva());
            facture.addLigne(ligne);
        }
        facture.recalculer();
        factures.save(facture);

        ControlerResultat resultat = controler(facture);
        Rapprochement rapprochement = new Rapprochement();
        rapprochement.setFacture(facture);
        rapprochement.setConforme(resultat.conforme());
        rapprochement.setEcartQuantite(resultat.ecartQuantite());
        rapprochement.setEcartPrix(resultat.ecartPrix());
        rapprochement.setMessage(resultat.message());
        rapprochement.setControleur(audit.utilisateurCourant());
        rapprochements.save(rapprochement);

        if (resultat.conforme()) {
            validerInterne(facture);
            audit.historique(TypeDocument.FACTURE, facture.getId(), facture.getReference(),
                    "Facture validee apres rapprochement", StatutFacture.SAISIE.name(), StatutFacture.VALIDEE.name(),
                    resultat.message());
        } else {
            facture.setStatut(StatutFacture.BLOQUEE);
            facture.setMotifBlocage(resultat.message());
            factures.save(facture);
            audit.historique(TypeDocument.FACTURE, facture.getId(), facture.getReference(),
                    "Facture bloquee par le rapprochement", StatutFacture.SAISIE.name(), StatutFacture.BLOQUEE.name(),
                    resultat.message());
        }
        return facture;
    }

    /** Recontrole une facture bloquee apres correction de reception ou de saisie. */
    @Transactional
    public Facture recontroler(Long factureId) {
        Facture facture = charger(factureId);
        if (facture.getStatut() == StatutFacture.VALIDEE) {
            throw new MetierException("Cette facture est deja validee");
        }
        ControlerResultat resultat = controler(facture);
        Rapprochement rapprochement = new Rapprochement();
        rapprochement.setFacture(facture);
        rapprochement.setConforme(resultat.conforme());
        rapprochement.setEcartQuantite(resultat.ecartQuantite());
        rapprochement.setEcartPrix(resultat.ecartPrix());
        rapprochement.setMessage(resultat.message());
        rapprochement.setControleur(audit.utilisateurCourant());
        rapprochements.save(rapprochement);
        if (resultat.conforme()) {
            validerInterne(facture);
            facture.setMotifBlocage(null);
            factures.save(facture);
            audit.historique(TypeDocument.FACTURE, facture.getId(), facture.getReference(),
                    "Facture debloquee apres recontrole", StatutFacture.BLOQUEE.name(), StatutFacture.VALIDEE.name(),
                    resultat.message());
        } else {
            facture.setMotifBlocage(resultat.message());
            factures.save(facture);
        }
        return facture;
    }

    /** Exception finance motivee : autorise la comptabilisation et le paiement malgre l'ecart. */
    @Transactional
    public Facture debloquerParException(Long factureId, String motif) {
        Facture facture = charger(factureId);
        if (facture.getStatut() != StatutFacture.BLOQUEE) {
            throw new MetierException("Seule une facture bloquee peut etre debloquee");
        }
        if (motif == null || motif.isBlank()) {
            throw new MetierException("Une exception exige une justification");
        }
        ControlerResultat resultat = controler(facture);
        Rapprochement rapprochement = new Rapprochement();
        rapprochement.setFacture(facture);
        rapprochement.setConforme(false);
        rapprochement.setEcartQuantite(resultat.ecartQuantite());
        rapprochement.setEcartPrix(resultat.ecartPrix());
        rapprochement.setMessage("Exception Finance autorisee : " + motif + " (" + resultat.message() + ")");
        rapprochement.setControleur(audit.utilisateurCourant());
        rapprochements.save(rapprochement);

        validerInterne(facture);
        facture.setMotifBlocage("Exception Finance : " + motif);
        factures.save(facture);
        audit.historique(TypeDocument.FACTURE, facture.getId(), facture.getReference(),
                "Deblocage par exception Finance", StatutFacture.BLOQUEE.name(), StatutFacture.VALIDEE.name(), motif);
        audit.audit("EXCEPTION_FACTURE", facture.getReference(), motif);
        return facture;
    }

    private void validerInterne(Facture facture) {
        for (LigneFacture ligne : facture.getLignes()) {
            if (ligne.getLigneCommande() != null) {
                LigneCommande ligneCommande = ligne.getLigneCommande();
                ligneCommande.setQuantiteFacturee(ligneCommande.getQuantiteFacturee().add(ligne.getQuantite()));
            }
        }
        facture.setStatut(StatutFacture.VALIDEE);
        facture.setDateValidation(LocalDateTime.now());
        factures.save(facture);
    }

    public record ControlerResultat(boolean conforme, BigDecimal ecartQuantite, BigDecimal ecartPrix, String message) {
    }

    /** Controle ligne a ligne des quantites acceptees et des prix convenus. */
    public ControlerResultat controler(Facture facture) {
        BigDecimal tolerancePrix = parametres.decimal(Parametre.TOLERANCE_PRIX);
        BigDecimal toleranceQuantite = parametres.decimal(Parametre.TOLERANCE_QUANTITE);
        BigDecimal ecartQuantiteMax = BigDecimal.ZERO;
        BigDecimal ecartPrixMax = BigDecimal.ZERO;
        List<String> anomalies = new ArrayList<>();

        for (LigneFacture ligne : facture.getLignes()) {
            if (ligne.getLigneCommande() == null) {
                anomalies.add("Ligne sans reference de commande : " + ligne.getDesignation());
                continue;
            }
            LigneCommande commande = ligne.getLigneCommande();
            BigDecimal acceptable = commande.getQuantiteRecue().subtract(commande.getQuantiteFacturee());
            BigDecimal ecartQte = ligne.getQuantite().subtract(acceptable);
            if (ecartQte.signum() > 0 && ecartQte.compareTo(toleranceQuantite) > 0) {
                ecartQuantiteMax = ecartQuantiteMax.max(ecartQte);
                anomalies.add("Quantite facturee " + ligne.getQuantite() + " > quantite acceptee " + acceptable
                        + " pour " + commande.getDesignation() + " (excedent " + ecartQte + ")");
            }
            if (commande.getPrixUnitaire().signum() > 0) {
                BigDecimal ecart = ligne.getPrixUnitaire().subtract(commande.getPrixUnitaire())
                        .abs().multiply(BigDecimal.valueOf(100))
                        .divide(commande.getPrixUnitaire(), 2, RoundingMode.HALF_UP);
                if (ecart.compareTo(tolerancePrix) > 0) {
                    ecartPrixMax = ecartPrixMax.max(ecart);
                    anomalies.add("Ecart de prix de " + ecart + "% sur " + commande.getDesignation()
                            + " (facture " + ligne.getPrixUnitaire() + ", commande " + commande.getPrixUnitaire() + ")");
                }
            }
        }
        if (anomalies.isEmpty()) {
            return new ControlerResultat(true, BigDecimal.ZERO, BigDecimal.ZERO,
                    "Rapprochement conforme : commande, reception et facture concordent");
        }
        return new ControlerResultat(false, ecartQuantiteMax, ecartPrixMax, String.join(" ; ", anomalies));
    }

    public BigDecimal montantPaye(Facture facture) {
        BigDecimal somme = affectations.sommeAffectee(facture.getId());
        return somme == null ? BigDecimal.ZERO : somme;
    }

    public BigDecimal resteDu(Facture facture) {
        BigDecimal reste = facture.getMontantTtc().subtract(montantPaye(facture));
        return reste.signum() < 0 ? BigDecimal.ZERO : reste;
    }

    public String statutPaiement(Facture facture) {
        BigDecimal paye = montantPaye(facture);
        if (paye.signum() <= 0) {
            return "A PAYER";
        }
        if (paye.compareTo(facture.getMontantTtc()) >= 0) {
            return "SOLDEE";
        }
        return "PARTIELLEMENT PAYEE";
    }

    public List<Facture> aPayer() {
        return factures.findByStatutOrderByDateCreationDesc(StatutFacture.VALIDEE);
    }

    public List<Rapprochement> historiqueRapprochements(Long factureId) {
        return rapprochements.findByFactureIdOrderByDateControleDesc(factureId);
    }

    public List<Facture> enRetard() {
        return factures.findByStatutInAndDateEcheanceBefore(List.of(StatutFacture.VALIDEE),
                java.time.LocalDate.now());
    }
}
