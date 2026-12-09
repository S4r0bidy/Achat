package com.sarobidy.achat.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "facture",
        uniqueConstraints = @UniqueConstraint(name = "uk_facture_fournisseur_numero",
                columnNames = {"fournisseur_id", "numero_fournisseur"}))
@Getter
@Setter
@NoArgsConstructor
public class Facture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String reference;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "fournisseur_id")
    private Fournisseur fournisseur;

    @Column(name = "numero_fournisseur", nullable = false, length = 60)
    private String numeroFournisseur;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "commande_id")
    private BonCommande bonCommande;

    @Column(nullable = false)
    private LocalDate dateFacture = LocalDate.now();

    @Column(nullable = false)
    private LocalDate dateEcheance = LocalDate.now().plusDays(30);

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutFacture statut = StatutFacture.SAISIE;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal montantHt = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal montantTva = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal montantTtc = BigDecimal.ZERO;

    @Column(length = 800)
    private String motifBlocage;

    @Column(nullable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();

    private LocalDateTime dateValidation;

    @OneToMany(mappedBy = "facture", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("id ASC")
    private List<LigneFacture> lignes = new ArrayList<>();

    public void addLigne(LigneFacture ligne) {
        ligne.setFacture(this);
        lignes.add(ligne);
    }

    public void recalculer() {
        BigDecimal ht = lignes.stream().map(LigneFacture::getMontantHt).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal tva = lignes.stream().map(LigneFacture::getMontantTva).reduce(BigDecimal.ZERO, BigDecimal::add);
        this.montantHt = ht.setScale(2, java.math.RoundingMode.HALF_UP);
        this.montantTva = tva.setScale(2, java.math.RoundingMode.HALF_UP);
        this.montantTtc = this.montantHt.add(this.montantTva);
    }
}
