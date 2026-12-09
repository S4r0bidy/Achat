package com.sarobidy.achat.repository;

import com.sarobidy.achat.domain.Rapprochement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RapprochementRepository extends JpaRepository<Rapprochement, Long> {
    Optional<Rapprochement> findFirstByFactureIdOrderByDateControleDesc(Long factureId);

    List<Rapprochement> findByFactureIdOrderByDateControleDesc(Long factureId);

    List<Rapprochement> findAllByOrderByDateControleDesc();
}
