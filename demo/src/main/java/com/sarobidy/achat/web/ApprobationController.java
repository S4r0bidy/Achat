package com.sarobidy.achat.web;

import com.sarobidy.achat.domain.Decision;
import com.sarobidy.achat.service.ApprobationService;
import com.sarobidy.achat.service.AuditService;
import com.sarobidy.achat.service.MetierException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/approbations")
@PreAuthorize("hasAnyRole('APPROBATEUR_N1','APPROBATEUR_N2','APPROBATEUR_N3','ADMIN','FINANCE','ACHETEUR','DEMANDEUR','MAGASINIER')")
public class ApprobationController {

    private final ApprobationService approbations;
    private final AuditService audit;

    public ApprobationController(ApprobationService approbations, AuditService audit) {
        this.approbations = approbations;
        this.audit = audit;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("mesEtapes", approbations.enAttentePour(audit.utilisateurCourant()));
        model.addAttribute("toutes", approbations.enAttente());
        model.addAttribute("historique", approbations.enAttente().isEmpty() ? null : null);
        return "approbations/liste";
    }

    @PostMapping("/{id}/decision")
    @PreAuthorize("hasAnyRole('APPROBATEUR_N1','APPROBATEUR_N2','APPROBATEUR_N3')")
    public String decider(@PathVariable Long id, @RequestParam Decision decision,
                          @RequestParam(required = false) String motif, RedirectAttributes ra) {
        try {
            approbations.decider(id, decision, motif, audit.utilisateurCourant());
            ra.addFlashAttribute("succes", "Decision " + decision.getLibelle() + " enregistree.");
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/approbations";
    }
}
