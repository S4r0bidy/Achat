package com.sarobidy.achat.domain;

public enum StatutFacture {
    SAISIE("Saisie"),
    VALIDEE("Validee"),
    BLOQUEE("Bloquee");

    private final String libelle;

    StatutFacture(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
