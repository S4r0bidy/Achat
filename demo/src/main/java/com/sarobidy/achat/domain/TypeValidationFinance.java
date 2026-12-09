package com.sarobidy.achat.domain;

public enum TypeValidationFinance {
    INITIALE("Validation financiere initiale"),
    REVALIDATION("Revalidation financiere");

    private final String libelle;

    TypeValidationFinance(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
