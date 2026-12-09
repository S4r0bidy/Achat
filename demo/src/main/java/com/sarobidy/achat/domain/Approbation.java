package com.sarobidy.achat.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Etape du circuit d'approbation (N1, N2, N3). */
@Entity
@Table(name = "approbation")
@Getter
@Setter
@NoArgsConstructor
public class Approbation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeDocument typeDocument = TypeDocument.DEMANDE;

    @Column(nullable = false)
    private Long documentId;

    @Column(length = 30)
    private String referenceDocument;

    @Column(nullable = false)
    private int niveau;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal montant = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutApprobation statut = StatutApprobation.EN_ATTENTE;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "approbateur_id")
    private Utilisateur approbateur;

    @Column(nullable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();

    private LocalDateTime dateDecision;

    @Column(length = 500)
    private String motif;

    public String getLibelleNiveau() {
        return "N" + niveau;
    }
}
