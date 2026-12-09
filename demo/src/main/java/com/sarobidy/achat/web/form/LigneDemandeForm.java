package com.sarobidy.achat.web.form;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class LigneDemandeForm {
    private Long articleId;
    private Long uniteId;
    private String description;
    private BigDecimal quantite = BigDecimal.ONE;
    private BigDecimal prixEstime;

    public boolean remplie() {
        return articleId != null && quantite != null && quantite.signum() > 0;
    }
}
