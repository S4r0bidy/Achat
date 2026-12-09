package com.sarobidy.achat.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "proforma")
@Getter
@Setter
@NoArgsConstructor
public class Proforma {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "consultation_id")
    private Consultation consultation;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "fournisseur_id")
    private Fournisseur fournisseur;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutProforma statut = StatutProforma.BROUILLON;

    @Column(nullable = false)
    private int delaiLivraisonJours = 0;

    @Column(nullable = false)
    private int delaiPaiementJours = 30;

    private LocalDate dateValidite;

    @Column(length = 600)
    private String conditions;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal montantHt = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal montantTva = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal montantTtc = BigDecimal.ZERO;

    @Column(precision = 8, scale = 2)
    private BigDecimal score;

    @Column(nullable = false)
    private boolean retenue = false;

    @Column(length = 800)
    private String justificationChoix;

    @Column(nullable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();

    @OneToMany(mappedBy = "proforma", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("id ASC")
    private List<LigneProforma> lignes = new ArrayList<>();

    public void addLigne(LigneProforma ligne) {
        ligne.setProforma(this);
        lignes.add(ligne);
    }

    public void recalculer() {
        BigDecimal ht = lignes.stream()
                .map(l -> l.getPrixUnitaire().multiply(l.getQuantite()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal tva = lignes.stream()
                .map(LigneProforma::getMontantTva)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.montantHt = ht.setScale(2, java.math.RoundingMode.HALF_UP);
        this.montantTva = tva.setScale(2, java.math.RoundingMode.HALF_UP);
        this.montantTtc = this.montantHt.add(this.montantTva);
    }
}
