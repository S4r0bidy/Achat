package com.sarobidy.achat.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/** Journal d'audit des actions sensibles (acces, administration, decisions). */
@Entity
@Table(name = "audit_log")
@Getter
@Setter
@NoArgsConstructor
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 40)
    private String utilisateur;

    @Column(nullable = false, length = 80)
    private String action;

    @Column(nullable = false, length = 200)
    private String cible;

    @Column(length = 800)
    private String details;

    @Column(nullable = false)
    private LocalDateTime dateAction = LocalDateTime.now();

    public AuditLog(String utilisateur, String action, String cible, String details) {
        this.utilisateur = utilisateur;
        this.action = action;
        this.cible = cible;
        this.details = details;
    }
}
