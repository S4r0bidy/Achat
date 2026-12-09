package com.sarobidy.achat.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "ligne_demande")
@Getter
@Setter
@NoArgsConstructor
public class LigneDemande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "demande_id")
    private DemandeAchat demande;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "article_id")
    private Article article;

    @Column(length = 400)
    private String description;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal quantite = BigDecimal.ONE;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "unite_id")
    private UniteMesure unite;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal prixEstime = BigDecimal.ZERO;

    /** Quantite couverte par le stock disponible lors de l'analyse. */
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal quantiteSatisfaiteStock = BigDecimal.ZERO;

    public BigDecimal getMontantLigne() {
        return prixEstime.multiply(quantite);
    }

    public BigDecimal getQuantiteAAcheter() {
        BigDecimal reste = quantite.subtract(quantiteSatisfaiteStock);
        return reste.signum() > 0 ? reste : BigDecimal.ZERO;
    }
}
