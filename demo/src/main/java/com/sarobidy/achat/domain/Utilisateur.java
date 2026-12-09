package com.sarobidy.achat.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/** Compte RH reference par l'application Achat (aucun second compte metier). */
@Entity
@Table(name = "utilisateur")
@Getter
@Setter
@NoArgsConstructor
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String identifiantRh;

    @Column(nullable = false, length = 120)
    private String nomComplet;

    @Column(nullable = false, length = 160)
    private String email;

    /** Remplace localement le fournisseur d'identite RH pour cette application autonome. */
    @Column(length = 120)
    private String motDePasse;

    @Column(nullable = false)
    private boolean actif = true;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "utilisateur_role", joinColumns = @JoinColumn(name = "utilisateur_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role", length = 30)
    private Set<RoleAchat> roles = new HashSet<>();

    @Column(nullable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();

    public boolean possede(RoleAchat role) {
        return roles.contains(role);
    }

    public String libelleRoles() {
        return roles.stream().map(RoleAchat::getLibelle).sorted().reduce((a, b) -> a + ", " + b).orElse("Aucun role");
    }
}
