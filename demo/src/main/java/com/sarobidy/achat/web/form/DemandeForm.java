package com.sarobidy.achat.web.form;

import com.sarobidy.achat.domain.PrioriteDemande;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class DemandeForm {
    private String besoin;
    private String justification;
    private Long serviceId;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateSouhaitee = LocalDate.now().plusDays(14);
    private PrioriteDemande priorite = PrioriteDemande.PRIX;
    private List<LigneDemandeForm> lignes = new ArrayList<>();

    public DemandeForm() {
        lignes.add(new LigneDemandeForm());
    }
}
