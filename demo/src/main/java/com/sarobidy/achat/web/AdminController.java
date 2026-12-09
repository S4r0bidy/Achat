package com.sarobidy.achat.web;

import com.sarobidy.achat.domain.*;
import com.sarobidy.achat.repository.*;
import com.sarobidy.achat.service.AuditService;
import com.sarobidy.achat.service.MetierException;
import com.sarobidy.achat.service.ParametreService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UtilisateurRepository utilisateurs;
    private final FournisseurRepository fournisseurs;
    private final CategorieRepository categories;
    private final UniteMesureRepository unites;
    private final ServiceDemandeurRepository services;
    private final ArticleRepository articles;
    private final TauxTvaRepository tvas;
    private final ParametreService parametres;
    private final AuditService audit;

    public AdminController(UtilisateurRepository utilisateurs, FournisseurRepository fournisseurs,
                           CategorieRepository categories, UniteMesureRepository unites,
                           ServiceDemandeurRepository services, ArticleRepository articles,
                           TauxTvaRepository tvas, ParametreService parametres, AuditService audit) {
        this.utilisateurs = utilisateurs;
        this.fournisseurs = fournisseurs;
        this.categories = categories;
        this.unites = unites;
        this.services = services;
        this.articles = articles;
        this.tvas = tvas;
        this.parametres = parametres;
        this.audit = audit;
    }

    @GetMapping("/utilisateurs")
    public String utilisateurs(Model model) {
        model.addAttribute("utilisateurs", utilisateurs.findAllByOrderByNomCompletAsc());
        model.addAttribute("roles", RoleAchat.values());
        return "admin/utilisateurs";
    }

    @PostMapping("/utilisateurs/{id}/roles")
    public String majRoles(@PathVariable Long id, @RequestParam(required = false) List<RoleAchat> roles,
                            RedirectAttributes ra) {
        Utilisateur utilisateur = utilisateurs.findById(id)
                .orElseThrow(() -> new MetierException("Utilisateur introuvable"));
        utilisateur.setRoles(roles == null ? EnumSet.noneOf(RoleAchat.class) : EnumSet.copyOf(roles));
        utilisateurs.save(utilisateur);
        AuditService auditService = audit;
        auditService.audit("HABILITATION", utilisateur.getIdentifiantRh(),
                "Roles Achat : " + utilisateur.libelleRoles());
        ra.addFlashAttribute("succes", "Roles mis a jour pour " + utilisateur.getNomComplet() + ".");
        return "redirect:/admin/utilisateurs";
    }

    @PostMapping("/utilisateurs/{id}/etat")
    public String basculerEtat(@PathVariable Long id, RedirectAttributes ra) {
        Utilisateur utilisateur = utilisateurs.findById(id)
                .orElseThrow(() -> new MetierException("Utilisateur introuvable"));
        utilisateur.setActif(!utilisateur.isActif());
        utilisateurs.save(utilisateur);
        audit.audit("ETAT_COMPTE", utilisateur.getIdentifiantRh(), utilisateur.isActif() ? "Active" : "Desactive");
        ra.addFlashAttribute("succes", "Etat du compte mis a jour.");
        return "redirect:/admin/utilisateurs";
    }

    @GetMapping("/referentiels")
    public String referentiels(Model model) {
        model.addAttribute("tousFournisseurs", fournisseurs.findAllByOrderByNomAsc());
        model.addAttribute("toutesCategories", categories.findAllByOrderByLibelleAsc());
        model.addAttribute("toutesUnites", unites.findAllByOrderByLibelleAsc());
        model.addAttribute("tousServices", services.findAllByOrderByLibelleAsc());
        model.addAttribute("tousArticles", articles.findAllByOrderByDesignationAsc());
        model.addAttribute("toutesTvas", tvas.findAllByOrderByTauxAsc());
        return "admin/referentiels";
    }

    @PostMapping("/fournisseurs")
    public String creerFournisseur(@RequestParam String code, @RequestParam String nom,
                                   @RequestParam(required = false) String email,
                                   @RequestParam(required = false) String telephone,
                                   @RequestParam(defaultValue = "30") int delaiPaiementJours,
                                   RedirectAttributes ra) {
        try {
            if (code.isBlank() || nom.isBlank()) {
                throw new MetierException("Le code et le nom du fournisseur sont obligatoires");
            }
            Fournisseur fournisseur = new Fournisseur();
            fournisseur.setCode(code.trim());
            fournisseur.setNom(nom.trim());
            fournisseur.setEmail(email);
            fournisseur.setTelephone(telephone);
            fournisseur.setDelaiPaiementJours(delaiPaiementJours);
            fournisseurs.save(fournisseur);
            audit.audit("REFERENTIEL", code, "Creation du fournisseur " + nom);
            ra.addFlashAttribute("succes", "Fournisseur cree.");
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        } catch (Exception e) {
            ra.addFlashAttribute("erreur", "Creation impossible : le code fournisseur existe deja ?");
        }
        return "redirect:/admin/referentiels";
    }

    @PostMapping("/articles")
    public String creerArticle(@RequestParam String code, @RequestParam String designation,
                               @RequestParam Long categorieId, @RequestParam Long uniteId,
                               @RequestParam BigDecimal prixReference,
                               @RequestParam(defaultValue = "0") BigDecimal stockInitial,
                               RedirectAttributes ra) {
        try {
            Article article = new Article();
            article.setCode(code.trim());
            article.setDesignation(designation.trim());
            article.setCategorie(categories.findById(categorieId)
                    .orElseThrow(() -> new MetierException("Categorie invalide")));
            article.setUnite(unites.findById(uniteId)
                    .orElseThrow(() -> new MetierException("Unite invalide")));
            article.setPrixReference(prixReference);
            article.setStockDisponible(stockInitial);
            articles.save(article);
            audit.audit("REFERENTIEL", code, "Creation de l'article " + designation);
            ra.addFlashAttribute("succes", "Article cree.");
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        } catch (Exception e) {
            ra.addFlashAttribute("erreur", "Creation impossible : le code article existe deja ?");
        }
        return "redirect:/admin/referentiels";
    }

    @PostMapping("/categories")
    public String creerCategorie(@RequestParam String libelle, RedirectAttributes ra) {
        try {
            categories.save(new Categorie(libelle.trim()));
            ra.addFlashAttribute("succes", "Categorie creee.");
        } catch (Exception e) {
            ra.addFlashAttribute("erreur", "Categorie deja existante.");
        }
        return "redirect:/admin/referentiels";
    }

    @PostMapping("/unites")
    public String creerUnite(@RequestParam String code, @RequestParam String libelle, RedirectAttributes ra) {
        try {
            unites.save(new UniteMesure(code.trim().toUpperCase(), libelle.trim()));
            ra.addFlashAttribute("succes", "Unite creee.");
        } catch (Exception e) {
            ra.addFlashAttribute("erreur", "Code unite deja existant.");
        }
        return "redirect:/admin/referentiels";
    }

    @PostMapping("/services")
    public String creerService(@RequestParam String code, @RequestParam String libelle,
                               @RequestParam String centreCout, RedirectAttributes ra) {
        try {
            services.save(new ServiceDemandeur(code.trim().toUpperCase(), libelle.trim(), centreCout.trim()));
            ra.addFlashAttribute("succes", "Service cree.");
        } catch (Exception e) {
            ra.addFlashAttribute("erreur", "Code service deja existant.");
        }
        return "redirect:/admin/referentiels";
    }

    @PostMapping("/tva")
    public String creerTva(@RequestParam String libelle, @RequestParam BigDecimal taux, RedirectAttributes ra) {
        tvas.save(new TauxTva(libelle.trim(), taux));
        ra.addFlashAttribute("succes", "Taux de TVA cree.");
        return "redirect:/admin/referentiels";
    }

    @GetMapping("/parametres")
    public String parametres(Model model) {
        model.addAttribute("parametres", parametres.tous());
        return "admin/parametres";
    }

    @PostMapping("/parametres/{id}")
    public String majParametre(@PathVariable Long id, @RequestParam String valeur, RedirectAttributes ra) {
        try {
            parametres.mettreAJour(id, valeur);
            audit.audit("PARAMETRE", "id=" + id, "Nouvelle valeur : " + valeur);
            ra.addFlashAttribute("succes", "Parametre mis a jour.");
        } catch (MetierException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        } catch (NumberFormatException e) {
            ra.addFlashAttribute("erreur", "La valeur doit etre numerique.");
        }
        return "redirect:/admin/parametres";
    }

    @GetMapping("/audit")
    public String audit(Model model) {
        model.addAttribute("historiques", audit.derniersHistoriques());
        model.addAttribute("audits", audit.derniersAudits());
        return "admin/audit";
    }

    @ModelAttribute("rolesDisponibles")
    public Set<RoleAchat> rolesDisponibles() {
        return EnumSet.allOf(RoleAchat.class);
    }
}
