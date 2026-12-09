package com.sarobidy.achat.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "ligne_reception")
@Getter
@Setter
@NoArgsConstructor
public class LigneReception {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "reception_id")
    private Reception reception;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "ligne_commande_id")
    private LigneCommande ligneCommande;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal quantiteLivree = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal quantiteRecue = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal quantiteAcceptee = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal quantiteRefusee = BigDecimal.ZERO;

    /** Quantite au dela de la quantite commandee (a traiter en surplus). */
    public BigDecimal getQuantiteSurplus() {
        BigDecimal dejaRecu = ligneCommande.getQuantiteRecue();
        BigDecimal total = dejaRecu.add(quantiteAcceptee);
        BigDecimal surplus = total.subtract(ligneCommande.getQuantite());
        return surplus.signum() > 0 ? surplus : BigDecimal.ZERO;
    }
}
