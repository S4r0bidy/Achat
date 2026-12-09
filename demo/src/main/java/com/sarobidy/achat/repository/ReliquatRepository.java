package com.sarobidy.achat.repository;

import com.sarobidy.achat.domain.Reliquat;
import com.sarobidy.achat.domain.StatutReliquat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReliquatRepository extends JpaRepository<Reliquat, Long> {
    List<Reliquat> findAllByOrderByDateCreationDesc();

    List<Reliquat> findByStatutOrderByDateCreationDesc(StatutReliquat statut);

    List<Reliquat> findByBonCommandeId(Long bonCommandeId);

    List<Reliquat> findByLigneCommandeIdAndStatut(Long ligneCommandeId, StatutReliquat statut);

    long countByStatut(StatutReliquat statut);
}
