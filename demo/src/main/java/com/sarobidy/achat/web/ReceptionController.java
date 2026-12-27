package com.sarobidy.achat.web;

import com.sarobidy.achat.domain.BonCommande;
import com.sarobidy.achat.domain.Reception;
import com.sarobidy.achat.domain.StatutSurplus;
import com.sarobidy.achat.domain.TypeDocument;
import com.sarobidy.achat.repository.TraitementSurplusRepository;
import com.sarobidy.achat.service.AuditService;
import com.sarobidy.achat.service.CommandeService;
import com.sarobidy.achat.service.MetierException;
import com.sarobidy.achat.service.ReceptionService;
import com.sarobidy.achat.web.form.ReceptionForm;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/receptions")
@PreAuthorize("hasAnyRole('MAGASINIER','ACHETEUR','ADMIN')")
public class ReceptionController {

    private final ReceptionService receptions;
    private final CommandeService commandes;
    private final TraitementSurplusRepository surplus;
    private final AuditService audit;

    public ReceptionController(ReceptionService receptions, CommandeService commandes,
                               TraitementSurplusRepository surplus, AuditService audit) {
        this.receptions = receptions;
        this.commandes = commandes;
        this.surplus = surplus;
        this.audit = audit;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("receptions", receptions.lister());
        model.addAttribute("aRecevoir", commandes.emises());
        return "receptions/liste";
    }

    @GetMapping("/nouvelle/{commandeId}")
    public String nouvelle(@PathVariable Long commandeId, Model model) {
        BonCommande commande = commandes.charger(commandeId);
        model.addAttribute("commande", commande);
        model.addAttribute("form", receptions.formulaire(commande));
        return "receptions/nouvelle";
    }

    @PostMapping("/{commandeId}")
    public String enregistrer(@PathVariable Long commandeId, @ModelAttribute("form") ReceptionForm form,
                              RedirectAttributes ra) {
        try {
            Reception reception = receptions.enregistrer(commandeId, form);
            ra.addFlashAttribute("succes", "Reception " + reception.getReference() + " enregistree en brouillon.");
            return "redirect:/receptions/" + reception.getId();
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/receptions/nouvelle/" + commandeId;
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Reception reception = receptions.charger(id);
        model.addAttribute("reception", reception);
        model.addAttribute("surplusLignes", surplus.findByStatutOrderByDateCreationDesc(StatutSurplus.EN_ATTENTE)
                .stream()
                .filter(t -> t.getLigneReception() != null && t.getLigneReception().getReception() != null
                        && id.equals(t.getLigneReception().getReception().getId()))
                .toList());
        model.addAttribute("historiques", audit.historiqueDocument(TypeDocument.RECEPTION, id));
        return "receptions/detail";
    }

    @PostMapping("/{id}/valider")
    public String valider(@PathVariable Long id, RedirectAttributes ra) {
        try {
            receptions.valider(id);
            ra.addFlashAttribute("succes", "Reception validee : stock mis a jour une seule fois.");
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/receptions/" + id;
    }
}
