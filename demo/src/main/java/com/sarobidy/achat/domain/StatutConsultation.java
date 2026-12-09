package com.sarobidy.achat.domain;

public enum StatutConsultation {
    OUVERTE("Ouverte"),
    CLOTUREE("Cloturee"),
    SELECTIONNEE("Selectionnee");

    private final String libelle;

    StatutConsultation(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
