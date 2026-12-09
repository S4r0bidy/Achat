package com.sarobidy.achat.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "fournisseur")
@Getter
@Setter
@NoArgsConstructor
public class Fournisseur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(nullable = false, length = 150)
    private String nom;

    @Column(length = 160)
    private String email;

    @Column(length = 40)
    private String telephone;

    @Column(length = 255)
    private String adresse;

    @Column(nullable = false)
    private int delaiPaiementJours = 30;

    @Column(nullable = false)
    private boolean actif = true;

    public BigDecimal getDelaiPaiementJoursDecimal() {
        return BigDecimal.valueOf(delaiPaiementJours);
    }
}
