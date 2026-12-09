package com.sarobidy.achat.repository;

import com.sarobidy.achat.domain.StatutSurplus;
import com.sarobidy.achat.domain.TraitementSurplus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TraitementSurplusRepository extends JpaRepository<TraitementSurplus, Long> {
    List<TraitementSurplus> findAllByOrderByDateCreationDesc();

    List<TraitementSurplus> findByStatutOrderByDateCreationDesc(StatutSurplus statut);

    List<TraitementSurplus> findByLigneReceptionId(Long ligneReceptionId);

    long countByStatut(StatutSurplus statut);
}
