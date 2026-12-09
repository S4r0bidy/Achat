package com.sarobidy.achat.domain;

public enum PrioriteDemande {
    PRIX("Prix"),
    DELAI("Delai de livraison");

    private final String libelle;

    PrioriteDemande(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
