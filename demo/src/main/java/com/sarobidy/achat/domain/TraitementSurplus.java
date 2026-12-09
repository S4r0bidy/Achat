package com.sarobidy.achat.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Surplus recu au dela de la quantite commandee : conserve (quarantaine) ou retourne. */
@Entity
@Table(name = "traitement_surplus")
@Getter
@Setter
@NoArgsConstructor
public class TraitementSurplus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "ligne_reception_id")
    private LigneReception ligneReception;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal quantite = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ModeSurplus mode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatutSurplus statut = StatutSurplus.EN_ATTENTE;

    @Column(nullable = false)
    private boolean validationAcheteur = false;

    @Column(nullable = false)
    private boolean validationFinance = false;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "auteur_acheteur_id")
    private Utilisateur auteurAcheteur;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "auteur_finance_id")
    private Utilisateur auteurFinance;

    @Column(length = 600)
    private String motif;

    @Column(nullable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();

    public boolean isDoublementValide() {
        return validationAcheteur && validationFinance;
    }
}
