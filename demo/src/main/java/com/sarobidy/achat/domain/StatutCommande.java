package com.sarobidy.achat.domain;

public enum StatutCommande {
    BROUILLON("Brouillon"),
    EMISE("Emise"),
    PARTIELLEMENT_RECEPTIONNEE("Partiellement receptionnee"),
    RECEPTIONNEE("Receptionnee"),
    CLOTUREE("Cloturee");

    private final String libelle;

    StatutCommande(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
