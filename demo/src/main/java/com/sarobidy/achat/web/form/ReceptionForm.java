package com.sarobidy.achat.web.form;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ReceptionForm {
    private String numeroBonLivraison;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateReception = LocalDate.now();
    private List<LigneReceptionForm> lignes = new ArrayList<>();
}
