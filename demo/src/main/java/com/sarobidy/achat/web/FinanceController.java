package com.sarobidy.achat.web;

import com.sarobidy.achat.domain.Decision;
import com.sarobidy.achat.domain.DemandeAchat;
import com.sarobidy.achat.repository.DemandeAchatRepository;
import com.sarobidy.achat.service.AuditService;
import com.sarobidy.achat.service.FinanceService;
import com.sarobidy.achat.service.MetierException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/finance")
@PreAuthorize("hasAnyRole('FINANCE','ADMIN')")
public class FinanceController {

    private final FinanceService finance;
    private final DemandeAchatRepository demandes;
    private final AuditService audit;

    public FinanceController(FinanceService finance, DemandeAchatRepository demandes, AuditService audit) {
        this.finance = finance;
        this.demandes = demandes;
        this.audit = audit;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("aControler", demandes.findByStatutInOrderByDateCreationDesc(
                java.util.List.of(com.sarobidy.achat.domain.StatutDemande.EN_VALIDATION_FINANCIERE)));
        model.addAttribute("aRevalider", demandes.findByStatutInOrderByDateCreationDesc(
                java.util.List.of(com.sarobidy.achat.domain.StatutDemande.OFFRE_SELECTIONNEE)));
        model.addAttribute("seuil", finance.seuilSimplifie());
        return "finance/index";
    }

    @PostMapping("/{id}/decision")
    public String decider(@PathVariable Long id, @RequestParam Decision decision,
                          @RequestParam(required = false) String motif, RedirectAttributes ra) {
        try {
            finance.decider(id, decision, motif, audit.utilisateurCourant());
            ra.addFlashAttribute("succes", "Decision Finance enregistree : " + decision.getLibelle() + ".");
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/demandes/" + id;
    }
}
