package com.sarobidy.achat.domain;

public enum StatutDemande {
    BROUILLON("Brouillon"),
    SOUMISE("Soumise"),
    EN_VALIDATION_FINANCIERE("En validation financiere"),
    VALIDEE_FINANCE("Validee Finance"),
    EN_CONSULTATION("En consultation"),
    OFFRE_SELECTIONNEE("Offre selectionnee"),
    EN_APPROBATION("En approbation"),
    APPROUVEE("Approuvee"),
    COMMANDEE("Commandee"),
    PARTIELLEMENT_SATISFAITE("Partiellement satisfaite par le stock"),
    CLOTUREE("Cloturee"),
    REJETEE("Rejetee"),
    ANNULEE("Annulee");

    private final String libelle;

    StatutDemande(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
