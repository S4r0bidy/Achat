package com.sarobidy.achat.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "consultation")
@Getter
@Setter
@NoArgsConstructor
public class Consultation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String reference;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "demande_id")
    private DemandeAchat demande;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutConsultation statut = StatutConsultation.OUVERTE;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "auteur_id")
    private Utilisateur auteur;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "consultation_fournisseur",
            joinColumns = @JoinColumn(name = "consultation_id"),
            inverseJoinColumns = @JoinColumn(name = "fournisseur_id"))
    private Set<Fournisseur> fournisseursSollicites = new HashSet<>();

    @Column(length = 800)
    private String justificationException;

    @Column(nullable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();

    private LocalDateTime dateCloture;

    public long getNombreFournisseurs() {
        return fournisseursSollicites.size();
    }
}
