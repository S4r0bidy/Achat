package com.sarobidy.achat.web;

import com.sarobidy.achat.domain.Utilisateur;
import com.sarobidy.achat.service.ApprobationService;
import com.sarobidy.achat.service.AuditService;
import com.sarobidy.achat.service.DemandeService;
import com.sarobidy.achat.service.TableauDeBordService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class TableauDeBordController {

    private final TableauDeBordService tableauDeBord;
    private final ApprobationService approbations;
    private final DemandeService demandes;
    private final AuditService audit;

    public TableauDeBordController(TableauDeBordService tableauDeBord, ApprobationService approbations,
                                   DemandeService demandes, AuditService audit) {
        this.tableauDeBord = tableauDeBord;
        this.approbations = approbations;
        this.demandes = demandes;
        this.audit = audit;
    }

    @GetMapping({"/", "/tableau-de-bord"})
    public String tableauDeBord(Model model) {
        Utilisateur utilisateur = audit.utilisateurCourant();
        model.addAttribute("indicateurs", tableauDeBord.indicateurs(utilisateur));
        model.addAttribute("mesApprobations", approbations.enAttentePour(utilisateur));
        model.addAttribute("dernieresDemandes", demandes.listerPour(utilisateur).stream().limit(8).toList());
        return "tableau-de-bord";
    }
}
