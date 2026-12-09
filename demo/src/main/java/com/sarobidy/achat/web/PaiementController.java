package com.sarobidy.achat.web;

import com.sarobidy.achat.domain.Facture;
import com.sarobidy.achat.domain.Paiement;
import com.sarobidy.achat.domain.TypeDocument;
import com.sarobidy.achat.service.AuditService;
import com.sarobidy.achat.service.FactureService;
import com.sarobidy.achat.service.MetierException;
import com.sarobidy.achat.service.PaiementService;
import com.sarobidy.achat.web.form.PaiementForm;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/paiements")
@PreAuthorize("hasAnyRole('FINANCE','ADMIN')")
public class PaiementController {

    private final PaiementService paiements;
    private final FactureService factures;
    private final AuditService audit;

    public PaiementController(PaiementService paiements, FactureService factures, AuditService audit) {
        this.paiements = paiements;
        this.factures = factures;
        this.audit = audit;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("paiements", paiements.lister());
        model.addAttribute("factureService", factures);
        model.addAttribute("enRetard", factures.enRetard());
        return "paiements/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("form", new PaiementForm());
        return "paiements/nouveau";
    }

    @PostMapping
    public String creer(@ModelAttribute("form") PaiementForm form, RedirectAttributes ra) {
        try {
            Paiement paiement = paiements.creer(form);
            ra.addFlashAttribute("succes", "Paiement " + paiement.getReference() + " enregistre.");
            return "redirect:/paiements/" + paiement.getId();
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/paiements/nouveau";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Paiement paiement = paiements.charger(id);
        model.addAttribute("paiement", paiement);
        model.addAttribute("factureService", factures);
        model.addAttribute("facturesPayables", paiements.facturesPayables());
        model.addAttribute("historiques", audit.historiqueDocument(TypeDocument.PAIEMENT, id));
        return "paiements/detail";
    }

    @PostMapping("/{id}/affecter")
    public String affecter(@PathVariable Long id, @RequestParam Long factureId,
                           @RequestParam BigDecimal montant, RedirectAttributes ra) {
        try {
            Paiement paiement = paiements.affecter(id, factureId, montant);
            ra.addFlashAttribute("succes", "Affectation enregistree. Disponible : "
                    + paiement.getMontantDisponible() + " Ar.");
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/paiements/" + id;
    }
}
