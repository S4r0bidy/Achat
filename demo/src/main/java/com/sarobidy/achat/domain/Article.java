package com.sarobidy.achat.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "article")
@Getter
@Setter
@NoArgsConstructor
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(nullable = false, length = 180)
    private String designation;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categorie_id")
    private Categorie categorie;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "unite_id")
    private UniteMesure unite;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal prixReference = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal stockDisponible = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal stockQuarantaine = BigDecimal.ZERO;

    @Column(nullable = false)
    private boolean actif = true;

    public boolean isDisponible() {
        return actif && stockDisponible.compareTo(BigDecimal.ZERO) > 0;
    }
}
