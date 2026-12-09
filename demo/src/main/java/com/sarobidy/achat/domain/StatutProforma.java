package com.sarobidy.achat.domain;

public enum StatutProforma {
    BROUILLON("Brouillon"),
    SOUMISE("Soumise"),
    RETENUE("Retenue"),
    NON_RETENUE("Non retenue");

    private final String libelle;

    StatutProforma(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
