package com.sarobidy.achat.domain;

public enum StatutReliquat {
    OUVERT("Ouvert"),
    SOLDE("Solde");

    private final String libelle;

    StatutReliquat(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
