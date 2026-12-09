package com.sarobidy.achat.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "ligne_commande")
@Getter
@Setter
@NoArgsConstructor
public class LigneCommande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "commande_id")
    private BonCommande bonCommande;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "article_id")
    private Article article;

    @Column(nullable = false, length = 180)
    private String designation;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal quantite = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal prixUnitaire = BigDecimal.ZERO;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal tauxTva = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal quantiteRecue = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal quantiteFacturee = BigDecimal.ZERO;

    public BigDecimal getMontantHt() {
        return prixUnitaire.multiply(quantite).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getMontantTva() {
        return getMontantHt().multiply(tauxTva).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal getQuantiteRestante() {
        BigDecimal reste = quantite.subtract(quantiteRecue);
        return reste.signum() > 0 ? reste : BigDecimal.ZERO;
    }
}
