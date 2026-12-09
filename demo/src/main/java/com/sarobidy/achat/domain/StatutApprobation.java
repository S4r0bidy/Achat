package com.sarobidy.achat.domain;

public enum StatutApprobation {
    EN_ATTENTE("En attente"),
    APPROUVEE("Approuvee"),
    REJETEE("Rejetee");

    private final String libelle;

    StatutApprobation(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
