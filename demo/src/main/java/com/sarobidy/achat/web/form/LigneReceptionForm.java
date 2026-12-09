package com.sarobidy.achat.web.form;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class LigneReceptionForm {
    private Long ligneCommandeId;
    private BigDecimal quantiteLivree = BigDecimal.ZERO;
    private BigDecimal quantiteRecue = BigDecimal.ZERO;
    private BigDecimal quantiteAcceptee = BigDecimal.ZERO;
    private BigDecimal quantiteRefusee = BigDecimal.ZERO;
}
