package com.sarobidy.achat.web;

import com.sarobidy.achat.domain.*;
import com.sarobidy.achat.repository.BonCommandeRepository;
import com.sarobidy.achat.service.*;
import com.sarobidy.achat.web.form.FactureForm;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/factures")
@PreAuthorize("hasAnyRole('FINANCE','ACHETEUR','ADMIN','MAGASINIER')")
public class FactureController {

    private final FactureService factures;
    private final PaiementService paiements;
    private final BonCommandeRepository commandes;
    private final AuditService audit;

    public FactureController(FactureService factures, PaiementService paiements,
                             BonCommandeRepository commandes, AuditService audit) {
        this.factures = factures;
        this.paiements = paiements;
        this.commandes = commandes;
        this.audit = audit;
    }

    @GetMapping
    public String liste(Model model) {
        List<Facture> toutes = factures.lister();
        model.addAttribute("factures", toutes);
        model.addAttribute("factureService", factures);
        model.addAttribute("enRetard", factures.enRetard());
        return "factures/liste";
    }

    @GetMapping("/nouvelle/{commandeId}")
    public String nouvelle(@PathVariable Long commandeId, Model model) {
        BonCommande commande = commandes.findById(commandeId)
                .orElseThrow(() -> new MetierException("Bon de commande introuvable"));
        model.addAttribute("commande", commande);
        model.addAttribute("form", factures.formulaire(commande));
        return "factures/nouvelle";
    }

    @PostMapping
    public String saisir(@ModelAttribute("form") FactureForm form, RedirectAttributes ra) {
        try {
            Facture facture = factures.saisir(form);
            if (facture.getStatut() == StatutFacture.VALIDEE) {
                ra.addFlashAttribute("succes", "Facture " + facture.getReference()
                        + " validee : rapprochement conforme.");
            } else {
                ra.addFlashAttribute("erreur", "Facture " + facture.getReference()
                        + " bloquee : " + facture.getMotifBlocage());
            }
            return "redirect:/factures/" + facture.getId();
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/factures/nouvelle/" + form.getCommandeId();
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Facture facture = factures.charger(id);
        model.addAttribute("facture", facture);
        model.addAttribute("rapprochements", factures.historiqueRapprochements(id));
        model.addAttribute("montantPaye", factures.montantPaye(facture));
        model.addAttribute("resteDu", factures.resteDu(facture));
        model.addAttribute("statutPaiement", factures.statutPaiement(facture));
        model.addAttribute("paiements", paiements.lister());
        model.addAttribute("historiques", audit.historiqueDocument(TypeDocument.FACTURE, id));
        return "factures/detail";
    }

    @PostMapping("/{id}/recontroler")
    @PreAuthorize("hasAnyRole('FINANCE','ADMIN')")
    public String recontroler(@PathVariable Long id, RedirectAttributes ra) {
        try {
            factures.recontroler(id);
            ra.addFlashAttribute("succes", "Recontrole effectue.");
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/factures/" + id;
    }

    @PostMapping("/{id}/debloquer")
    @PreAuthorize("hasAnyRole('FINANCE','ADMIN')")
    public String debloquer(@PathVariable Long id, @RequestParam String motif, RedirectAttributes ra) {
        try {
            factures.debloquerParException(id, motif);
            ra.addFlashAttribute("succes", "Facture debloquee par exception Finance motivee.");
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/factures/" + id;
    }
}
