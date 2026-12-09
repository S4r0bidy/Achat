package com.sarobidy.achat.web.form;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ReceptionForm {
    private String numeroBonLivraison;
    private LocalDate dateReception = LocalDate.now();
    private List<LigneReceptionForm> lignes = new ArrayList<>();
}
