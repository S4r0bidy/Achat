package com.sarobidy.achat.service;

import com.sarobidy.achat.domain.Facture;
import com.sarobidy.achat.domain.LigneCommande;
import com.sarobidy.achat.domain.LigneFacture;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Regles de rapprochement a trois pieces et tolerances configurables. */
class FactureServiceTest {

    private final ParametreService parametres = mock(ParametreService.class);
    private final FactureService service = new FactureService(null, null, null, null, null, null,
            parametres, null);

    private Facture factureAvec(int quantiteFacturee, String prixFacture, String prixCommande,
                               BigDecimal quantiteAcceptee) {
        LigneCommande ligneCommande = new LigneCommande();
        ligneCommande.setDesignation("Onduleur");
        ligneCommande.setQuantite(new BigDecimal("100"));
        ligneCommande.setPrixUnitaire(new BigDecimal(prixCommande));
        ligneCommande.setQuantiteRecue(quantiteAcceptee);
        ligneCommande.setQuantiteFacturee(BigDecimal.ZERO);

        LigneFacture ligne = new LigneFacture();
        ligne.setLigneCommande(ligneCommande);
        ligne.setDesignation("Onduleur");
        ligne.setQuantite(BigDecimal.valueOf(quantiteFacturee));
        ligne.setPrixUnitaire(new BigDecimal(prixFacture));
        ligne.setTauxTva(new BigDecimal("20"));

        Facture facture = new Facture();
        facture.addLigne(ligne);
        facture.recalculer();
        return facture;
    }

    @Test
    void factureConformeQuandQuantiteEtPrixCorrespondent() {
        when(parametres.decimal("facture.tolerance.prix")).thenReturn(new BigDecimal("2"));
        when(parametres.decimal("facture.tolerance.quantite")).thenReturn(BigDecimal.ZERO);

        FactureService.ControlerResultat resultat = service.controler(
                factureAvec(55, "1000", "1000", new BigDecimal("55")));

        assertThat(resultat.conforme()).isTrue();
    }

    @Test
    void cinqUnitesExcedentairesBloquentLaFacture() {
        when(parametres.decimal("facture.tolerance.prix")).thenReturn(new BigDecimal("2"));
        when(parametres.decimal("facture.tolerance.quantite")).thenReturn(BigDecimal.ZERO);

        // 55 acceptees en reception, 60 facturees : les 5 unites excedentaires sont bloquees
        FactureService.ControlerResultat resultat = service.controler(
                factureAvec(60, "1000", "1000", new BigDecimal("55")));

        assertThat(resultat.conforme()).isFalse();
        assertThat(resultat.ecartQuantite()).isEqualByComparingTo("5");
        assertThat(resultat.message()).contains("excedent 5");
    }

    @Test
    void ecartDePrixAuDelaDeLaToleranceBloqueLaFacture() {
        when(parametres.decimal("facture.tolerance.prix")).thenReturn(new BigDecimal("2"));
        when(parametres.decimal("facture.tolerance.quantite")).thenReturn(BigDecimal.ZERO);

        FactureService.ControlerResultat resultat = service.controler(
                factureAvec(55, "1030", "1000", new BigDecimal("55")));

        assertThat(resultat.conforme()).isFalse();
        assertThat(resultat.ecartPrix()).isEqualByComparingTo("3");
    }

    @Test
    void niveauApprobationSuitLesSeuils() {
        ApprobationService roleService = null;
        assertThat(ApprobationService.roleDuNiveau(1)).isEqualTo(com.sarobidy.achat.domain.RoleAchat.APPROBATEUR_N1);
        assertThat(ApprobationService.roleDuNiveau(3)).isEqualTo(com.sarobidy.achat.domain.RoleAchat.APPROBATEUR_N3);
        assertThat(roleService).isNull();
    }
}
