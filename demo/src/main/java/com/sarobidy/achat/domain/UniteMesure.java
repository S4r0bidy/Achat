package com.sarobidy.achat.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "unite_mesure")
@Getter
@Setter
@NoArgsConstructor
public class UniteMesure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false, length = 60)
    private String libelle;

    @Column(nullable = false)
    private boolean actif = true;

    public UniteMesure(String code, String libelle) {
        this.code = code;
        this.libelle = libelle;
    }
}
