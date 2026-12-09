package com.sarobidy.achat.repository;

import com.sarobidy.achat.domain.LigneDemande;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LigneDemandeRepository extends JpaRepository<LigneDemande, Long> {
}
