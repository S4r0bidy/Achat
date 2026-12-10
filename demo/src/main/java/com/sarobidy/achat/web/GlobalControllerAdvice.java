package com.sarobidy.achat.web;

import com.sarobidy.achat.domain.Parametre;
import com.sarobidy.achat.domain.Utilisateur;
import com.sarobidy.achat.repository.ArticleRepository;
import com.sarobidy.achat.repository.FournisseurRepository;
import com.sarobidy.achat.repository.ServiceDemandeurRepository;
import com.sarobidy.achat.repository.TauxTvaRepository;
import com.sarobidy.achat.repository.UniteMesureRepository;
import com.sarobidy.achat.service.AuditService;
import com.sarobidy.achat.service.MetierException;
import com.sarobidy.achat.service.ParametreService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.ModelAndView;

import java.math.BigDecimal;
import java.util.List;

@ControllerAdvice
public class GlobalControllerAdvice {

    private final AuditService audit;
    private final ServiceDemandeurRepository services;
    private final FournisseurRepository fournisseurs;
    private final ArticleRepository articles;
    private final UniteMesureRepository unites;
    private final TauxTvaRepository tvas;
    private final ParametreService parametres;

    public GlobalControllerAdvice(AuditService audit, ServiceDemandeurRepository services,
                                  FournisseurRepository fournisseurs, ArticleRepository articles,
                                  UniteMesureRepository unites, TauxTvaRepository tvas,
                                  ParametreService parametres) {
        this.audit = audit;
        this.services = services;
        this.fournisseurs = fournisseurs;
        this.articles = articles;
        this.unites = unites;
        this.tvas = tvas;
        this.parametres = parametres;
    }

    @ModelAttribute("utilisateurCourant")
    public Utilisateur utilisateurCourant() {
        return audit.utilisateurCourantOptional().orElse(null);
    }

    /** Chemin demande, pour marquer l'entree active de la barre laterale. */
    @ModelAttribute("chemin")
    public String chemin(jakarta.servlet.http.HttpServletRequest requete) {
        return requete.getRequestURI();
    }

    @ModelAttribute("services")
    public List<?> services() {
        return services.findByActifTrueOrderByLibelleAsc();
    }

    @ModelAttribute("fournisseurs")
    public List<?> fournisseurs() {
        return fournisseurs.findByActifTrueOrderByNomAsc();
    }

    @ModelAttribute("articles")
    public List<?> articles() {
        return articles.findByActifTrueOrderByDesignationAsc();
    }

    @ModelAttribute("unites")
    public List<?> unites() {
        return unites.findAllByOrderByLibelleAsc();
    }

    @ModelAttribute("tvas")
    public List<?> tvas() {
        return tvas.findByActifTrueOrderByTauxAsc();
    }

    /** Seuils issus des parametres, pour un affichage coherent avec les controles serveur. */
    @ModelAttribute("seuilSimplifie")
    public BigDecimal seuilSimplifie() {
        return parametres.decimal(Parametre.SEUIL_CIRCUIT_SIMPLIFIE);
    }

    @ModelAttribute("seuilN1")
    public BigDecimal seuilN1() {
        return parametres.decimal(Parametre.SEUIL_APPROBATION_N1);
    }

    @ModelAttribute("seuilN2")
    public BigDecimal seuilN2() {
        return parametres.decimal(Parametre.SEUIL_APPROBATION_N2);
    }

    @ExceptionHandler(MetierException.class)
    public ModelAndView regleMetier(MetierException ex) {
        ModelAndView mav = new ModelAndView("erreur");
        mav.addObject("message", ex.getMessage());
        mav.setStatus(org.springframework.http.HttpStatus.BAD_REQUEST);
        return mav;
    }

    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ModelAndView accesRefuse(org.springframework.security.access.AccessDeniedException ex) {
        ModelAndView mav = new ModelAndView("erreur");
        mav.addObject("message", "Acces refuse : votre compte ne possede pas la permission requise.");
        mav.setStatus(org.springframework.http.HttpStatus.FORBIDDEN);
        return mav;
    }
}
