package com.sarobidy.achat.domain;

public enum StatutReception {
    BROUILLON("Brouillon"),
    VALIDEE("Validee");

    private final String libelle;

    StatutReception(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
