package com.sarobidy.achat.web;

import com.sarobidy.achat.domain.*;
import com.sarobidy.achat.repository.FournisseurRepository;
import com.sarobidy.achat.service.ConsultationService;
import com.sarobidy.achat.service.DemandeService;
import com.sarobidy.achat.service.MetierException;
import com.sarobidy.achat.service.ParametreService;
import com.sarobidy.achat.web.form.LigneProformaForm;
import com.sarobidy.achat.web.form.ProformaForm;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/consultations")
@PreAuthorize("hasAnyRole('ACHETEUR','ADMIN')")
public class ConsultationController {

    private final ConsultationService consultations;
    private final DemandeService demandes;
    private final FournisseurRepository fournisseurs;
    private final ParametreService parametres;

    public ConsultationController(ConsultationService consultations, DemandeService demandes,
                                  FournisseurRepository fournisseurs, ParametreService parametres) {
        this.consultations = consultations;
        this.demandes = demandes;
        this.fournisseurs = fournisseurs;
        this.parametres = parametres;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("consultations", consultations.lister());
        return "consultations/liste";
    }

    @GetMapping("/nouvelle/{demandeId}")
    public String nouvelle(@PathVariable Long demandeId, Model model) {
        DemandeAchat demande = demandes.charger(demandeId);
        model.addAttribute("demande", demande);
        model.addAttribute("minimum", parametres.entier(Parametre.NB_MIN_FOURNISSEURS));
        model.addAttribute("tousFournisseurs", fournisseurs.findByActifTrueOrderByNomAsc());
        return "consultations/nouvelle";
    }

    @PostMapping
    public String creer(@RequestParam Long demandeId,
                        @RequestParam(required = false) List<Long> fournisseurIds,
                        @RequestParam(required = false) String justificationException,
                        RedirectAttributes ra) {
        try {
            Consultation consultation = consultations.creer(demandeId, fournisseurIds, justificationException);
            ra.addFlashAttribute("succes", "Consultation " + consultation.getReference() + " creee.");
            return "redirect:/consultations/" + consultation.getId();
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/consultations/nouvelle/" + demandeId;
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Consultation consultation = consultations.charger(id);
        model.addAttribute("consultation", consultation);
        model.addAttribute("offres", consultations.comparer(id));
        model.addAttribute("tvaListe", List.of(new BigDecimal("0"), new BigDecimal("10"), new BigDecimal("20")));
        model.addAttribute("minimum", parametres.entier(Parametre.NB_MIN_FOURNISSEURS));
        return "consultations/detail";
    }

    @PostMapping("/{id}/fournisseurs")
    public String ajouterFournisseur(@PathVariable Long id, @RequestParam Long fournisseurId, RedirectAttributes ra) {
        try {
            consultations.ajouterFournisseur(id, fournisseurId);
            ra.addFlashAttribute("succes", "Fournisseur ajoute a la consultation.");
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/consultations/" + id;
    }

    @PostMapping("/{id}/cloturer")
    public String cloturer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            consultations.cloturer(id);
            ra.addFlashAttribute("succes", "Consultation cloturee.");
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/consultations/" + id;
    }

    @GetMapping("/{id}/proforma")
    public String formulaireProforma(@PathVariable Long id, @RequestParam Long fournisseurId, Model model) {
        Consultation consultation = consultations.charger(id);
        ProformaForm form = new ProformaForm();
        form.setFournisseurId(fournisseurId);
        for (LigneDemande ligne : consultation.getDemande().getLignes()) {
            LigneProformaForm ligneForm = new LigneProformaForm();
            ligneForm.setLigneDemandeId(ligne.getId());
            ligneForm.setDesignation(ligne.getArticle().getDesignation());
            ligneForm.setQuantite(ligne.getQuantiteAAcheter());
            ligneForm.setPrixUnitaire(ligne.getArticle().getPrixReference());
            ligneForm.setTauxTva(new BigDecimal("20"));
            form.getLignes().add(ligneForm);
        }
        model.addAttribute("consultation", consultation);
        model.addAttribute("form", form);
        return "consultations/proforma";
    }

    @PostMapping("/{id}/proforma")
    public String enregistrerProforma(@PathVariable Long id, @ModelAttribute("form") ProformaForm form,
                                      RedirectAttributes ra) {
        try {
            consultations.enregistrerProforma(id, form);
            ra.addFlashAttribute("succes", "Pro-forma enregistree.");
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/consultations/" + id;
    }

    @PostMapping("/{id}/comparer")
    public String comparer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            consultations.comparer(id);
            ra.addFlashAttribute("succes", "Comparaison des offres mise a jour.");
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/consultations/" + id;
    }

    @PostMapping("/{id}/selectionner")
    public String selectionner(@PathVariable Long id, @RequestParam Long proformaId,
                               @RequestParam String justification, RedirectAttributes ra) {
        try {
            Proforma choisie = consultations.selectionner(id, proformaId, justification);
            validationSuggestion(choisie);
            ra.addFlashAttribute("succes", "Fournisseur " + choisie.getFournisseur().getNom()
                    + " retenu. Revalidation Finance attendue.");
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/consultations/" + id;
        }
        return "redirect:/consultations/" + id;
    }

    private void validationSuggestion(Proforma choisie) {
        // Le score et la justification sont deja persistes ; la revalidation Finance suit.
    }
}
