package com.sarobidy.achat.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "paiement")
@Getter
@Setter
@NoArgsConstructor
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String reference;

    @Column(nullable = false)
    private LocalDate datePaiement = LocalDate.now();

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal montant = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal montantAffecte = BigDecimal.ZERO;

    @Column(nullable = false, length = 40)
    private String moyen = "VIREMENT";

    @Column(length = 80)
    private String referenceBancaire;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "auteur_id")
    private Utilisateur auteur;

    @Column(nullable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();

    @OneToMany(mappedBy = "paiement", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<AffectationPaiement> affectations = new ArrayList<>();

    public BigDecimal getMontantDisponible() {
        return montant.subtract(montantAffecte);
    }

    public void addAffectation(AffectationPaiement affectation) {
        affectation.setPaiement(this);
        affectations.add(affectation);
        montantAffecte = montantAffecte.add(affectation.getMontant());
    }
}
