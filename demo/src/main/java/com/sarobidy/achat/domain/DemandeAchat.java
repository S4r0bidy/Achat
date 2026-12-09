package com.sarobidy.achat.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "demande_achat")
@Getter
@Setter
@NoArgsConstructor
public class DemandeAchat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String reference;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "demandeur_id")
    private Utilisateur demandeur;

    @Column(nullable = false, length = 500)
    private String besoin;

    @Column(length = 2000)
    private String justification;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "service_id")
    private ServiceDemandeur service;

    @Column(nullable = false)
    private LocalDate dateSouhaitee;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PrioriteDemande priorite = PrioriteDemande.PRIX;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private StatutDemande statut = StatutDemande.BROUILLON;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal montantEstime = BigDecimal.ZERO;

    @Column(nullable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();

    private LocalDateTime dateSoumission;

    private LocalDateTime dateCloture;

    @Column(length = 500)
    private String motifRejet;

    @Column(nullable = false)
    private boolean stockAnalyse = false;

    @OneToMany(mappedBy = "demande", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("id ASC")
    private List<LigneDemande> lignes = new ArrayList<>();

    public void addLigne(LigneDemande ligne) {
        ligne.setDemande(this);
        lignes.add(ligne);
    }

    public BigDecimal getMontantSatisfaitStock() {
        return lignes.stream()
                .map(l -> l.getPrixEstime().multiply(l.getQuantiteSatisfaiteStock()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
