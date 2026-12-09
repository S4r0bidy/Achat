package com.sarobidy.achat.domain;

public enum RoleAchat {
    ADMIN("Administrateur Achat"),
    DEMANDEUR("Demandeur"),
    ACHETEUR("Acheteur"),
    FINANCE("Finance"),
    MAGASINIER("Magasinier"),
    APPROBATEUR_N1("Approbateur N1"),
    APPROBATEUR_N2("Approbateur N2"),
    APPROBATEUR_N3("Approbateur N3");

    private final String libelle;

    RoleAchat(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
