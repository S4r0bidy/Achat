package com.sarobidy.achat.domain;

public enum TypeMouvementStock {
    ENTREE_STOCK("Entree en stock"),
    SORTIE_STOCK("Sortie de stock"),
    ENTREE_QUARANTAINE("Entree en quarantaine"),
    SORTIE_QUARANTAINE("Sortie de quarantaine"),
    RETOUR_FOURNISSEUR("Retour fournisseur");

    private final String libelle;

    TypeMouvementStock(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
