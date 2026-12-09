package com.sarobidy.achat.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "categorie")
@Getter
@Setter
@NoArgsConstructor
public class Categorie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String libelle;

    @Column(nullable = false)
    private boolean actif = true;

    public Categorie(String libelle) {
        this.libelle = libelle;
    }
}
