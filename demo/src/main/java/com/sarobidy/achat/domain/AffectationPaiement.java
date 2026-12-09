package com.sarobidy.achat.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "affectation_paiement")
@Getter
@Setter
@NoArgsConstructor
public class AffectationPaiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "paiement_id")
    private Paiement paiement;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "facture_id")
    private Facture facture;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal montant = BigDecimal.ZERO;

    @Column(nullable = false)
    private LocalDateTime dateAffectation = LocalDateTime.now();
}
