package com.sarobidy.achat.repository;

import com.sarobidy.achat.domain.Reception;
import com.sarobidy.achat.domain.StatutReception;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReceptionRepository extends JpaRepository<Reception, Long> {
    List<Reception> findAllByOrderByDateReceptionDesc();

    List<Reception> findByBonCommandeIdOrderByDateReceptionDesc(Long bonCommandeId);

    List<Reception> findByStatutOrderByDateReceptionDesc(StatutReception statut);

    long countByStatut(StatutReception statut);

    boolean existsByReference(String reference);
}
