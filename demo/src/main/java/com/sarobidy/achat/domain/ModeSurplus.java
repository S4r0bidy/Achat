package com.sarobidy.achat.domain;

public enum ModeSurplus {
    CONSERVE("Surplus conserve"),
    RETOURNE("Surplus retourne");

    private final String libelle;

    ModeSurplus(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
