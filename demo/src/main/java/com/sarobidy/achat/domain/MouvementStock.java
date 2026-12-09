package com.sarobidy.achat.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Mouvement de stock trace (entree, sortie, quarantaine, retour). */
@Entity
@Table(name = "mouvement_stock")
@Getter
@Setter
@NoArgsConstructor
public class MouvementStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "article_id")
    private Article article;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TypeMouvementStock type;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal quantite = BigDecimal.ZERO;

    @Column(nullable = false, length = 40)
    private String referenceDocument;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeDocument typeDocument;

    @Column(nullable = false)
    private LocalDateTime dateMouvement = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "auteur_id")
    private Utilisateur auteur;

    public MouvementStock(Article article, TypeMouvementStock type, BigDecimal quantite,
                          TypeDocument typeDocument, String referenceDocument, Utilisateur auteur) {
        this.article = article;
        this.type = type;
        this.quantite = quantite;
        this.typeDocument = typeDocument;
        this.referenceDocument = referenceDocument;
        this.auteur = auteur;
    }
}
