package com.sarobidy.achat.web.form;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class PaiementForm {
    private BigDecimal montant = BigDecimal.ZERO;
    private LocalDate datePaiement = LocalDate.now();
    private String moyen = "VIREMENT";
    private String referenceBancaire;
}
