package com.sarobidy.achat.domain;

public enum StatutSurplus {
    EN_ATTENTE("En attente de double validation"),
    APPROUVE("Approuve, en quarantaine"),
    RETOURNE("Retourne au fournisseur"),
    MIS_A_DISPOSITION("Mis a disposition");

    private final String libelle;

    StatutSurplus(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
