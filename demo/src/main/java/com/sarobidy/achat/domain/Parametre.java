package com.sarobidy.achat.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Parametre metier configurable (seuils, tolerances, delais). */
@Entity
@Table(name = "parametre")
@Getter
@Setter
@NoArgsConstructor
public class Parametre {

    public static final String SEUIL_CIRCUIT_SIMPLIFIE = "seuil.circuit.simplifie";
    public static final String VALIDATION_FINANCE_SOUS_SEUIL = "finance.validation.sous.seuil";
    public static final String SEUIL_APPROBATION_N1 = "approbation.seuil.n1";
    public static final String SEUIL_APPROBATION_N2 = "approbation.seuil.n2";
    public static final String NB_MIN_FOURNISSEURS = "consultation.nb.fournisseurs.min";
    public static final String TOLERANCE_PRIX = "facture.tolerance.prix";
    public static final String TOLERANCE_QUANTITE = "facture.tolerance.quantite";
    public static final String POIDS_PRIX = "comparaison.poids.prix";
    public static final String POIDS_DELAI = "comparaison.poids.delai";
    public static final String POIDS_PAIEMENT = "comparaison.poids.paiement";
    public static final String TAUX_TVA_DEFAUT = "tva.taux.defaut";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String cle;

    @Column(nullable = false, length = 120)
    private String valeur;

    @Column(nullable = false, length = 180)
    private String libelle;

    @Column(length = 400)
    private String description;

    @Column(nullable = false)
    private LocalDateTime dateModification = LocalDateTime.now();

    public Parametre(String cle, String valeur, String libelle, String description) {
        this.cle = cle;
        this.valeur = valeur;
        this.libelle = libelle;
        this.description = description;
    }

    public BigDecimal valeurDecimal() {
        return new BigDecimal(valeur);
    }

    public int valeurEntier() {
        return Integer.parseInt(valeur);
    }

    public boolean valeurBooleenne() {
        return Boolean.parseBoolean(valeur);
    }
}
