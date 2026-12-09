package com.sarobidy.achat.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/** Historique metier d'un document : action, etats, auteur, date, motif. */
@Entity
@Table(name = "historique")
@Getter
@Setter
@NoArgsConstructor
public class Historique {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeDocument typeDocument;

    @Column(nullable = false)
    private Long documentId;

    @Column(nullable = false, length = 30)
    private String referenceDocument;

    @Column(nullable = false, length = 160)
    private String action;

    @Column(length = 80)
    private String ancienEtat;

    @Column(length = 80)
    private String nouvelEtat;

    @Column(length = 40)
    private String utilisateur;

    @Column(nullable = false)
    private LocalDateTime dateAction = LocalDateTime.now();

    @Column(length = 800)
    private String motif;

    public Historique(TypeDocument typeDocument, Long documentId, String referenceDocument, String action,
                      String ancienEtat, String nouvelEtat, String utilisateur, String motif) {
        this.typeDocument = typeDocument;
        this.documentId = documentId;
        this.referenceDocument = referenceDocument;
        this.action = action;
        this.ancienEtat = ancienEtat;
        this.nouvelEtat = nouvelEtat;
        this.utilisateur = utilisateur;
        this.motif = motif;
    }
}
