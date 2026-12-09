package com.sarobidy.achat.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "reception")
@Getter
@Setter
@NoArgsConstructor
public class Reception {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String reference;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "commande_id")
    private BonCommande bonCommande;

    @Column(length = 60)
    private String numeroBonLivraison;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutReception statut = StatutReception.BROUILLON;

    @Column(nullable = false)
    private LocalDate dateReception = LocalDate.now();

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "auteur_id")
    private Utilisateur auteur;

    @Column(nullable = false)
    private boolean stockApplique = false;

    private LocalDateTime dateValidation;

    @OneToMany(mappedBy = "reception", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("id ASC")
    private List<LigneReception> lignes = new ArrayList<>();

    public void addLigne(LigneReception ligne) {
        ligne.setReception(this);
        lignes.add(ligne);
    }
}
