package com.sarobidy.achat.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Resultat du rapprochement a trois pieces (commande / reception / facture). */
@Entity
@Table(name = "rapprochement")
@Getter
@Setter
@NoArgsConstructor
public class Rapprochement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "facture_id")
    private Facture facture;

    @Column(nullable = false)
    private boolean conforme;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal ecartQuantite = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal ecartPrix = BigDecimal.ZERO;

    @Column(nullable = false, length = 1000)
    private String message;

    @Column(nullable = false)
    private LocalDateTime dateControle = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "controleur_id")
    private Utilisateur controleur;
}
