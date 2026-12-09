package com.sarobidy.achat.web.form;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class FactureForm {
    private Long fournisseurId;
    private Long commandeId;
    private String numeroFournisseur;
    private LocalDate dateFacture = LocalDate.now();
    private LocalDate dateEcheance = LocalDate.now().plusDays(30);
    private List<LigneFactureForm> lignes = new ArrayList<>();
}
