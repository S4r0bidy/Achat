package com.sarobidy.achat.web.form;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class FactureForm {
    private Long fournisseurId;
    private Long commandeId;
    private String numeroFournisseur;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateFacture = LocalDate.now();
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateEcheance = LocalDate.now().plusDays(30);
    private List<LigneFactureForm> lignes = new ArrayList<>();
}
