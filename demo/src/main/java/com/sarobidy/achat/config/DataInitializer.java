package com.sarobidy.achat.config;

import com.sarobidy.achat.domain.*;
import com.sarobidy.achat.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/** Charge les donnees de reference et les comptes de demonstration au premier demarrage. */
@Component
@ConditionalOnProperty(name = "achat.seed", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

    private final UtilisateurRepository utilisateurs;
    private final FournisseurRepository fournisseurs;
    private final CategorieRepository categories;
    private final UniteMesureRepository unites;
    private final ServiceDemandeurRepository services;
    private final ArticleRepository articles;
    private final TauxTvaRepository tvas;
    private final ParametreRepository parametres;
    private final PasswordEncoder encoder;

    public DataInitializer(UtilisateurRepository utilisateurs, FournisseurRepository fournisseurs,
                           CategorieRepository categories, UniteMesureRepository unites,
                           ServiceDemandeurRepository services, ArticleRepository articles,
                           TauxTvaRepository tvas, ParametreRepository parametres, PasswordEncoder encoder) {
        this.utilisateurs = utilisateurs;
        this.fournisseurs = fournisseurs;
        this.categories = categories;
        this.unites = unites;
        this.services = services;
        this.articles = articles;
        this.tvas = tvas;
        this.parametres = parametres;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedUtilisateurs();
        seedParametres();
        seedReferentiels();
    }

    private void seedUtilisateurs() {
        if (utilisateurs.count() > 0) {
            return;
        }
        creerUtilisateur("admin", "Administrateur Achat", "admin@achat.local", "admin123", RoleAchat.ADMIN);
        creerUtilisateur("demandeur", "Rakoto Demandeur", "demandeur@achat.local", "demandeur123", RoleAchat.DEMANDEUR);
        creerUtilisateur("acheteur", "Rasoa Acheteur", "acheteur@achat.local", "acheteur123", RoleAchat.ACHETEUR);
        creerUtilisateur("finance", "Rabe Finance", "finance@achat.local", "finance123", RoleAchat.FINANCE);
        creerUtilisateur("magasinier", "Randria Magasinier", "magasinier@achat.local", "magasinier123", RoleAchat.MAGASINIER);
        creerUtilisateur("appro1", "Andry Approbateur N1", "appro1@achat.local", "appro1-123", RoleAchat.APPROBATEUR_N1);
        creerUtilisateur("appro2", "Bao Approbateur N2", "appro2@achat.local", "appro2-123", RoleAchat.APPROBATEUR_N2);
        creerUtilisateur("appro3", "Celia Approbateur N3", "appro3@achat.local", "appro3-123", RoleAchat.APPROBATEUR_N3);
        creerUtilisateur("direction", "Direction Generale", "direction@achat.local", "direction123",
                RoleAchat.ADMIN, RoleAchat.APPROBATEUR_N3);
        // Compte RH desactive : doit etre refuse a l'acces Achat
        Utilisateur parti = creerUtilisateur("sortant", "Salarie Sortant", "sortant@achat.local", "sortant123", RoleAchat.DEMANDEUR);
        parti.setActif(false);
        utilisateurs.save(parti);
    }

    private Utilisateur creerUtilisateur(String identifiant, String nom, String email, String motDePasse, RoleAchat... roles) {
        Utilisateur u = new Utilisateur();
        u.setIdentifiantRh(identifiant);
        u.setNomComplet(nom);
        u.setEmail(email);
        u.setMotDePasse(encoder.encode(motDePasse));
        u.setRoles(Set.of(roles));
        u.setActif(true);
        return utilisateurs.save(u);
    }

    private void seedParametres() {
        if (parametres.count() > 0) {
            return;
        }
        parametres.saveAll(List.of(
                new Parametre(Parametre.SEUIL_CIRCUIT_SIMPLIFIE, "200000", "Seuil du circuit simplifie (Ar)",
                        "Montant estime HT a partir duquel le circuit complet est obligatoire."),
                new Parametre(Parametre.VALIDATION_FINANCE_SOUS_SEUIL, "false", "Validation Finance sous le seuil",
                        "Active ou desactive la validation Finance pour les demandes sous le seuil."),
                new Parametre(Parametre.SEUIL_APPROBATION_N1, "1000000", "Seuil d'approbation N1 (Ar)",
                        "Montant TTC jusqu'auquel une approbation N1 suffit."),
                new Parametre(Parametre.SEUIL_APPROBATION_N2, "5000000", "Seuil d'approbation N2 (Ar)",
                        "Montant TTC jusqu'auquel une approbation N2 suffit."),
                new Parametre(Parametre.NB_MIN_FOURNISSEURS, "3", "Nombre minimum de fournisseurs",
                        "Nombre minimum de fournisseurs consultes, sauf exception justifiee."),
                new Parametre(Parametre.TOLERANCE_PRIX, "2", "Tolerance de prix (%)",
                        "Ecart de prix tolere lors du rapprochement facture."),
                new Parametre(Parametre.TOLERANCE_QUANTITE, "0", "Tolerance de quantite",
                        "Ecart de quantite tolere lors du rapprochement facture."),
                new Parametre(Parametre.POIDS_PRIX, "0.5", "Poids du critere prix",
                        "Poids du prix dans le score de comparaison (priorite prix)."),
                new Parametre(Parametre.POIDS_DELAI, "0.3", "Poids du delai de livraison",
                        "Poids du delai de livraison dans le score de comparaison."),
                new Parametre(Parametre.POIDS_PAIEMENT, "0.2", "Poids du delai de paiement",
                        "Poids du delai de paiement dans le score de comparaison.")
        ));
    }

    private void seedReferentiels() {
        if (categories.count() == 0) {
            categories.saveAll(List.of(new Categorie("Informatique"), new Categorie("Fournitures de bureau"),
                    new Categorie("Maintenance"), new Categorie("Consommables")));
        }
        if (unites.count() == 0) {
            unites.saveAll(List.of(new UniteMesure("U", "Unite"), new UniteMesure("KG", "Kilogramme"),
                    new UniteMesure("L", "Litre"), new UniteMesure("MOIS", "Mois"),
                    new UniteMesure("FORFAIT", "Forfait"), new UniteMesure("BOITE", "Boite")));
        }
        if (tvas.count() == 0) {
            tvas.saveAll(List.of(new TauxTva("TVA 20%", new BigDecimal("20")),
                    new TauxTva("TVA 10%", new BigDecimal("10")),
                    new TauxTva("Exonere", BigDecimal.ZERO)));
        }
        if (services.count() == 0) {
            services.saveAll(List.of(new ServiceDemandeur("INFO", "Service Informatique", "CC-INFO"),
                    new ServiceDemandeur("LOG", "Service Logistique", "CC-LOG"),
                    new ServiceDemandeur("PROD", "Service Production", "CC-PROD"),
                    new ServiceDemandeur("ADM", "Service Administratif", "CC-ADM")));
        }
        if (fournisseurs.count() == 0) {
            fournisseurs.saveAll(List.of(fournisseur("F001", "Alpha Informatique", "contact@alpha.mg", "034 11 111 11", 30),
                    fournisseur("F002", "Beta Solutions", "contact@beta.mg", "034 22 222 22", 45),
                    fournisseur("F003", "Gamma Fournitures", "contact@gamma.mg", "034 33 333 33", 15),
                    fournisseur("F004", "Delta Services", "contact@delta.mg", "034 44 444 44", 60),
                    fournisseur("F005", "Epsilon Bureau", "contact@epsilon.mg", "034 55 555 55", 30)));
        }
        if (articles.count() == 0) {
            Categorie info = categories.findAll().stream().filter(c -> c.getLibelle().equals("Informatique")).findFirst().orElseThrow();
            Categorie bureau = categories.findAll().stream().filter(c -> c.getLibelle().equals("Fournitures de bureau")).findFirst().orElseThrow();
            Categorie maint = categories.findAll().stream().filter(c -> c.getLibelle().equals("Maintenance")).findFirst().orElseThrow();
            UniteMesure unite = unites.findAll().stream().filter(u -> u.getCode().equals("U")).findFirst().orElseThrow();
            UniteMesure mois = unites.findAll().stream().filter(u -> u.getCode().equals("MOIS")).findFirst().orElseThrow();
            articles.saveAll(List.of(
                    article("ART-001", "Ordinateur portable 14 pouces", info, unite, 2500000, 12),
                    article("ART-002", "Ecran 24 pouces", info, unite, 650000, 4),
                    article("ART-003", "Ramette papier A4", bureau, unite, 18000, 120),
                    article("ART-004", "Stylo bille bleu", bureau, unite, 800, 400),
                    article("ART-005", "Cartouche d'encre noire", info, unite, 145000, 2),
                    article("ART-006", "Onduleur 1000 VA", info, unite, 480000, 0),
                    article("ART-007", "Contrat maintenance serveur", maint, mois, 1200000, 0),
                    article("ART-008", "Cable reseau RJ45", info, unite, 12000, 60)
            ));
        }
    }

    private Fournisseur fournisseur(String code, String nom, String email, String tel, int delai) {
        Fournisseur f = new Fournisseur();
        f.setCode(code);
        f.setNom(nom);
        f.setEmail(email);
        f.setTelephone(tel);
        f.setDelaiPaiementJours(delai);
        return f;
    }

    private Article article(String code, String designation, Categorie categorie, UniteMesure unite,
                            double prix, double stock) {
        Article a = new Article();
        a.setCode(code);
        a.setDesignation(designation);
        a.setCategorie(categorie);
        a.setUnite(unite);
        a.setPrixReference(BigDecimal.valueOf(prix));
        a.setStockDisponible(BigDecimal.valueOf(stock));
        return a;
    }
}
