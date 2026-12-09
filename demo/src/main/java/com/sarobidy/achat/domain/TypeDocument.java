package com.sarobidy.achat.domain;

public enum TypeDocument {
    DEMANDE("Demande d'achat"),
    CONSULTATION("Consultation"),
    COMMANDE("Bon de commande"),
    RECEPTION("Reception"),
    FACTURE("Facture"),
    PAIEMENT("Paiement"),
    SURPLUS("Traitement de surplus");

    private final String libelle;

    TypeDocument(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
