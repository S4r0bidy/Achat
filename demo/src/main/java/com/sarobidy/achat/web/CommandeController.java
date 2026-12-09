package com.sarobidy.achat.web;

import com.sarobidy.achat.domain.BonCommande;
import com.sarobidy.achat.domain.TypeDocument;
import com.sarobidy.achat.repository.ReceptionRepository;
import com.sarobidy.achat.service.AuditService;
import com.sarobidy.achat.service.CommandeService;
import com.sarobidy.achat.service.MetierException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/commandes")
public class CommandeController {

    private final CommandeService commandes;
    private final ReceptionRepository receptions;
    private final AuditService audit;

    public CommandeController(CommandeService commandes, ReceptionRepository receptions, AuditService audit) {
        this.commandes = commandes;
        this.receptions = receptions;
        this.audit = audit;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("commandes", commandes.lister());
        return "commandes/liste";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        BonCommande commande = commandes.charger(id);
        model.addAttribute("commande", commande);
        model.addAttribute("historiques", audit.historiqueDocument(TypeDocument.COMMANDE, id));
        model.addAttribute("receptions", receptions.findByBonCommandeIdOrderByDateReceptionDesc(id));
        return "commandes/detail";
    }

    @GetMapping("/{id}/imprimer")
    public String imprimer(@PathVariable Long id, Model model) {
        model.addAttribute("commande", commandes.charger(id));
        return "commandes/imprimable";
    }

    @PostMapping("/{id}/emettre")
    @PreAuthorize("hasRole('ACHETEUR')")
    public String emettre(@PathVariable Long id, RedirectAttributes ra) {
        try {
            commandes.emettre(id);
            ra.addFlashAttribute("succes", "Bon de commande emis.");
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/commandes/" + id;
    }

    @PostMapping("/{id}/cloturer")
    @PreAuthorize("hasAnyRole('ACHETEUR','ADMIN')")
    public String cloturer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            commandes.cloturer(id);
            ra.addFlashAttribute("succes", "Bon de commande cloture.");
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/commandes/" + id;
    }
}
