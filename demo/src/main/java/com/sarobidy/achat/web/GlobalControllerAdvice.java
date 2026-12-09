package com.sarobidy.achat.web;

import com.sarobidy.achat.domain.Utilisateur;
import com.sarobidy.achat.repository.ArticleRepository;
import com.sarobidy.achat.repository.FournisseurRepository;
import com.sarobidy.achat.repository.ServiceDemandeurRepository;
import com.sarobidy.achat.repository.TauxTvaRepository;
import com.sarobidy.achat.repository.UniteMesureRepository;
import com.sarobidy.achat.service.AuditService;
import com.sarobidy.achat.service.MetierException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@ControllerAdvice
public class GlobalControllerAdvice {

    private final AuditService audit;
    private final ServiceDemandeurRepository services;
    private final FournisseurRepository fournisseurs;
    private final ArticleRepository articles;
    private final UniteMesureRepository unites;
    private final TauxTvaRepository tvas;

    public GlobalControllerAdvice(AuditService audit, ServiceDemandeurRepository services,
                                  FournisseurRepository fournisseurs, ArticleRepository articles,
                                  UniteMesureRepository unites, TauxTvaRepository tvas) {
        this.audit = audit;
        this.services = services;
        this.fournisseurs = fournisseurs;
        this.articles = articles;
        this.unites = unites;
        this.tvas = tvas;
    }

    @ModelAttribute("utilisateurCourant")
    public Utilisateur utilisateurCourant() {
        return audit.utilisateurCourantOptional().orElse(null);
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
