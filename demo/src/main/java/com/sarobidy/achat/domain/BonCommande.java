package com.sarobidy.achat.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bon_commande")
@Getter
@Setter
@NoArgsConstructor
public class BonCommande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String reference;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "demande_id")
    private DemandeAchat demande;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "fournisseur_id")
    private Fournisseur fournisseur;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "proforma_id")
    private Proforma proforma;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatutCommande statut = StatutCommande.BROUILLON;

    @Column(nullable = false)
    private int version = 1;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal montantHt = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal montantTva = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal montantTtc = BigDecimal.ZERO;

    @Column(nullable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();

    private LocalDate dateEmission;

    private LocalDate dateCloture;

    @Column(nullable = false)
    private int delaiLivraisonJours = 0;

    @Column(nullable = false)
    private int delaiPaiementJours = 30;

    @Column(length = 1000)
    private String observations;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cree_par_id")
    private Utilisateur creePar;

    @OneToMany(mappedBy = "bonCommande", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("id ASC")
    private List<LigneCommande> lignes = new ArrayList<>();

    public void addLigne(LigneCommande ligne) {
        ligne.setBonCommande(this);
        lignes.add(ligne);
    }

    public boolean isCloturable() {
        return lignes.stream().allMatch(l -> l.getQuantiteRecue().compareTo(l.getQuantite()) >= 0);
    }
}
