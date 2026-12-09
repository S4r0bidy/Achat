package com.sarobidy.achat.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "service_demandeur")
@Getter
@Setter
@NoArgsConstructor
public class ServiceDemandeur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false, length = 120)
    private String libelle;

    @Column(nullable = false, length = 40)
    private String centreCout;

    @Column(nullable = false)
    private boolean actif = true;

    public ServiceDemandeur(String code, String libelle, String centreCout) {
        this.code = code;
        this.libelle = libelle;
        this.centreCout = centreCout;
    }
}
