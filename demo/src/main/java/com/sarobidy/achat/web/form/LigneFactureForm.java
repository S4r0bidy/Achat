package com.sarobidy.achat.web.form;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class LigneFactureForm {
    private Long ligneCommandeId;
    private String designation;
    private BigDecimal quantite = BigDecimal.ZERO;
    private BigDecimal prixUnitaire = BigDecimal.ZERO;
    private BigDecimal tauxTva = BigDecimal.ZERO;
}
