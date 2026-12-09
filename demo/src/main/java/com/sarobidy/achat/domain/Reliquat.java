package com.sarobidy.achat.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Reste a livrer issu d'une reception incomplete. */
@Entity
@Table(name = "reliquat")
@Getter
@Setter
@NoArgsConstructor
public class Reliquat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "commande_id")
    private BonCommande bonCommande;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "ligne_commande_id")
    private LigneCommande ligneCommande;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "reception_id")
    private Reception reception;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal quantiteRestante = BigDecimal.ZERO;

    private LocalDate dateLivraisonPrevue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutReliquat statut = StatutReliquat.OUVERT;

    @Column(nullable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();
}
