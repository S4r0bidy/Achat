package com.sarobidy.achat.web.form;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ProformaForm {
    private Long fournisseurId;
    private int delaiLivraisonJours;
    private int delaiPaiementJours = 30;
    private LocalDate dateValidite = LocalDate.now().plusDays(30);
    private String conditions;
    private List<LigneProformaForm> lignes = new ArrayList<>();
}
