package com.sarobidy.achat.web;

import com.sarobidy.achat.domain.*;
import com.sarobidy.achat.repository.BonCommandeRepository;
import com.sarobidy.achat.repository.ConsultationRepository;
import com.sarobidy.achat.service.*;
import com.sarobidy.achat.web.form.DemandeForm;
import com.sarobidy.achat.web.form.LigneDemandeForm;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/demandes")
public class DemandeController {

    private final DemandeService demandes;
    private final FinanceService finance;
    private final ApprobationService approbations;
    private final ConsultationService consultations;
    private final CommandeService commandes;
    private final BonCommandeRepository commandesRepo;
    private final ConsultationRepository consultationsParDemande;
    private final AuditService audit;

    public DemandeController(DemandeService demandes, FinanceService finance, ApprobationService approbations,
                             ConsultationService consultations, CommandeService commandes,
                             BonCommandeRepository commandesRepo, ConsultationRepository consultationsParDemande,
                             AuditService audit) {
        this.demandes = demandes;
        this.finance = finance;
        this.approbations = approbations;
        this.consultations = consultations;
        this.commandes = commandes;
        this.commandesRepo = commandesRepo;
        this.consultationsParDemande = consultationsParDemande;
        this.audit = audit;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("demandes", demandes.listerPour(audit.utilisateurCourant()));
        model.addAttribute("titre", "Demandes d'achat");
        return "demandes/liste";
    }

    @GetMapping("/a-traiter")
    @PreAuthorize("hasAnyRole('ACHETEUR','ADMIN')")
    public String aTraiter(Model model) {
        model.addAttribute("demandes", demandes.parStatuts(StatutDemande.VALIDEE_FINANCE,
                StatutDemande.EN_CONSULTATION, StatutDemande.OFFRE_SELECTIONNEE, StatutDemande.APPROUVEE));
        model.addAttribute("titre", "Demandes a traiter");
        return "demandes/liste";
    }

    @GetMapping("/nouvelle")
    @PreAuthorize("hasAnyRole('DEMANDEUR','ACHETEUR','ADMIN','MAGASINIER')")
    public String nouvelle(Model model) {
        model.addAttribute("form", new DemandeForm());
        return "demandes/nouvelle";
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DEMANDEUR','ACHETEUR','ADMIN','MAGASINIER')")
    public String creer(@ModelAttribute("form") DemandeForm form, RedirectAttributes ra) {
        try {
            DemandeAchat demande = demandes.creer(audit.utilisateurCourant(), form);
            ra.addFlashAttribute("succes", "Demande " + demande.getReference() + " creee en brouillon.");
            return "redirect:/demandes/" + demande.getId();
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/demandes/nouvelle";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        DemandeAchat demande = demandes.charger(id);
        Utilisateur utilisateur = audit.utilisateurCourant();
        model.addAttribute("demande", demande);
        model.addAttribute("historiques", audit.historiqueDocument(TypeDocument.DEMANDE, id));
        model.addAttribute("validationsFinance", finance.historique(id));
        model.addAttribute("etapes", approbations.pourDocument(id, TypeDocument.DEMANDE));
        model.addAttribute("offreRetenue", finance.offreRetenue(demande));
        model.addAttribute("montantAchat", demandes.montantAchatRestant(demande));
        model.addAttribute("ligneForm", new LigneDemandeForm());
        model.addAttribute("commandeExistante", commandesRepo.findByDemandeId(id).stream().findFirst().orElse(null));
        Consultation consultation = consultationsParDemande.findByDemandeId(id).stream().findFirst().orElse(null);
        if (consultation != null) {
            model.addAttribute("consultation", consultation);
            model.addAttribute("offres", consultations.offres(consultation.getId()));
        }
        model.addAttribute("peutApprouver", !approbations.enAttentePour(utilisateur).isEmpty());
        return "demandes/detail";
    }

    @PostMapping("/{id}/soumettre")
    @PreAuthorize("hasAnyRole('DEMANDEUR','ACHETEUR','ADMIN','MAGASINIER')")
    public String soumettre(@PathVariable Long id, RedirectAttributes ra) {
        try {
            demandes.soumettre(id);
            ra.addFlashAttribute("succes", "Demande soumise : analyse de stock effectuee.");
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/demandes/" + id;
    }

    @PostMapping("/{id}/annuler")
    @PreAuthorize("hasAnyRole('DEMANDEUR','ACHETEUR','ADMIN')")
    public String annuler(@PathVariable Long id, @RequestParam String motif, RedirectAttributes ra) {
        try {
            demandes.annuler(id, motif);
            ra.addFlashAttribute("succes", "Demande annulee.");
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/demandes/" + id;
    }

    @PostMapping("/{id}/lignes")
    @PreAuthorize("hasAnyRole('DEMANDEUR','ACHETEUR','ADMIN')")
    public String ajouterLigne(@PathVariable Long id, @ModelAttribute("ligneForm") LigneDemandeForm ligne,
                               RedirectAttributes ra) {
        try {
            demandes.ajouterLigne(id, ligne);
            ra.addFlashAttribute("succes", "Ligne ajoutee.");
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/demandes/" + id;
    }

    @PostMapping("/{id}/lignes/{ligneId}/supprimer")
    @PreAuthorize("hasAnyRole('DEMANDEUR','ACHETEUR','ADMIN')")
    public String supprimerLigne(@PathVariable Long id, @PathVariable Long ligneId, RedirectAttributes ra) {
        try {
            demandes.supprimerLigne(id, ligneId);
            ra.addFlashAttribute("succes", "Ligne supprimee.");
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/demandes/" + id;
    }

    @PostMapping("/{id}/commander")
    @PreAuthorize("hasRole('ACHETEUR')")
    public String commander(@PathVariable Long id, RedirectAttributes ra) {
        try {
            BonCommande commande = commandes.creerDepuisDemande(id, audit.utilisateurCourant());
            ra.addFlashAttribute("succes", "Bon de commande " + commande.getReference() + " cree.");
            return "redirect:/commandes/" + commande.getId();
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/demandes/" + id;
        }
    }
}
