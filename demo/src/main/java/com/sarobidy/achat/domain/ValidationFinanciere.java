package com.sarobidy.achat.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "validation_financiere")
@Getter
@Setter
@NoArgsConstructor
public class ValidationFinanciere {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "demande_id")
    private DemandeAchat demande;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeValidationFinance type = TypeValidationFinance.INITIALE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Decision decision;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal montantControle = BigDecimal.ZERO;

    @Column(length = 500)
    private String motif;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "auteur_id")
    private Utilisateur auteur;

    @Column(nullable = false)
    private LocalDateTime dateDecision = LocalDateTime.now();
}
