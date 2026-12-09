package com.sarobidy.achat.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "taux_tva")
@Getter
@Setter
@NoArgsConstructor
public class TauxTva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 40)
    private String libelle;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal taux;

    @Column(nullable = false)
    private boolean actif = true;

    public TauxTva(String libelle, BigDecimal taux) {
        this.libelle = libelle;
        this.taux = taux;
    }
}
