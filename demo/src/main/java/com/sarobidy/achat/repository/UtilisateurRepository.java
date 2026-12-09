package com.sarobidy.achat.repository;

import com.sarobidy.achat.domain.RoleAchat;
import com.sarobidy.achat.domain.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByIdentifiantRh(String identifiantRh);

    List<Utilisateur> findAllByOrderByNomCompletAsc();

    List<Utilisateur> findByRolesContainingOrderByNomCompletAsc(RoleAchat role);

    long countByActifTrue();
}
