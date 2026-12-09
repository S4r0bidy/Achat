package com.sarobidy.achat.service;

import com.sarobidy.achat.domain.Parametre;
import com.sarobidy.achat.repository.ParametreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Acces typé aux seuils et tolerances configurables (aucune valeur codee en dur). */
@Service
public class ParametreService {

    private final ParametreRepository parametres;

    public ParametreService(ParametreRepository parametres) {
        this.parametres = parametres;
    }

    public BigDecimal decimal(String cle) {
        return parametres.findByCle(cle).map(Parametre::valeurDecimal).orElse(BigDecimal.ZERO);
    }

    public int entier(String cle) {
        return parametres.findByCle(cle).map(Parametre::valeurEntier).orElse(0);
    }

    public boolean booleen(String cle) {
        return parametres.findByCle(cle).map(Parametre::valeurBooleenne).orElse(false);
    }

    public String texte(String cle) {
        return parametres.findByCle(cle).map(Parametre::getValeur).orElse("");
    }

    public List<Parametre> tous() {
        return parametres.findAllByOrderByCleAsc();
    }

    @Transactional
    public void mettreAJour(Long id, String valeur) {
        Parametre parametre = parametres.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Parametre introuvable"));
        new BigDecimal(valeur); // controle de format pour les parametres numeriques
        parametre.setValeur(valeur);
        parametre.setDateModification(LocalDateTime.now());
        parametres.save(parametre);
    }

    public boolean circuitComplet(BigDecimal montant) {
        return montant.compareTo(decimal(Parametre.SEUIL_CIRCUIT_SIMPLIFIE)) >= 0;
    }

    public boolean validationFinanceRequise(BigDecimal montant) {
        return circuitComplet(montant) || booleen(Parametre.VALIDATION_FINANCE_SOUS_SEUIL);
    }

    /** Niveau d'approbation requis selon le montant (montant TTC retenu). */
    public int niveauApprobation(BigDecimal montant) {
        if (montant.compareTo(decimal(Parametre.SEUIL_APPROBATION_N2)) > 0) {
            return 3;
        }
        if (montant.compareTo(decimal(Parametre.SEUIL_APPROBATION_N1)) > 0) {
            return 2;
        }
        return 1;
    }
}
