package com.sarobidy.achat.domain;

public enum Decision {
    ACCEPTEE("Acceptee"),
    REFUSEE("Refusee");

    private final String libelle;

    Decision(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
