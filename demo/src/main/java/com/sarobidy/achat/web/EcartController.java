package com.sarobidy.achat.web;

import com.sarobidy.achat.domain.StatutReliquat;
import com.sarobidy.achat.domain.StatutSurplus;
import com.sarobidy.achat.repository.ReliquatRepository;
import com.sarobidy.achat.repository.TraitementSurplusRepository;
import com.sarobidy.achat.service.MetierException;
import com.sarobidy.achat.service.ReceptionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/ecarts")
@PreAuthorize("hasAnyRole('MAGASINIER','ACHETEUR','ADMIN','FINANCE')")
public class EcartController {

    private final ReliquatRepository reliquats;
    private final TraitementSurplusRepository surplus;
    private final ReceptionService receptions;

    public EcartController(ReliquatRepository reliquats, TraitementSurplusRepository surplus,
                           ReceptionService receptions) {
        this.reliquats = reliquats;
        this.surplus = surplus;
        this.receptions = receptions;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("reliquats", reliquats.findByStatutOrderByDateCreationDesc(StatutReliquat.OUVERT));
        model.addAttribute("reliquatsSoldes", reliquats.findByStatutOrderByDateCreationDesc(StatutReliquat.SOLDE));
        model.addAttribute("surplus", surplus.findAllByOrderByDateCreationDesc());
        model.addAttribute("enAttente", receptions.surplusEnAttente());
        model.addAttribute("statutSurplus", StatutSurplus.values());
        return "ecarts/index";
    }

    @PostMapping("/surplus/{id}/acheteur")
    @PreAuthorize("hasRole('ACHETEUR')")
    public String validerAcheteur(@PathVariable Long id, @RequestParam(required = false) String motif,
                                   RedirectAttributes ra) {
        try {
            receptions.validerSurplusAcheteur(id, motif);
            ra.addFlashAttribute("succes", "Validation Acheteur du surplus enregistree.");
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/ecarts";
    }

    @PostMapping("/surplus/{id}/finance")
    @PreAuthorize("hasRole('FINANCE')")
    public String validerFinance(@PathVariable Long id, @RequestParam(required = false) String motif,
                                  RedirectAttributes ra) {
        try {
            receptions.validerSurplusFinance(id, motif);
            ra.addFlashAttribute("succes", "Validation Finance du surplus enregistree.");
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/ecarts";
    }

    @PostMapping("/surplus/{id}/disposition")
    @PreAuthorize("hasAnyRole('MAGASINIER','ADMIN')")
    public String mettreADisposition(@PathVariable Long id, RedirectAttributes ra) {
        try {
            receptions.mettreADisposition(id);
            ra.addFlashAttribute("succes", "Surplus transfere en stock disponible.");
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/ecarts";
    }

    @PostMapping("/surplus/{id}/retour")
    @PreAuthorize("hasAnyRole('MAGASINIER','ACHETEUR','ADMIN')")
    public String retourner(@PathVariable Long id, @RequestParam String motif, RedirectAttributes ra) {
        try {
            receptions.retournerSurplus(id, motif);
            ra.addFlashAttribute("succes", "Surplus retourne au fournisseur.");
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/ecarts";
    }
}
