package com.sarobidy.achat.repository;

import com.sarobidy.achat.domain.ValidationFinanciere;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ValidationFinanciereRepository extends JpaRepository<ValidationFinanciere, Long> {
    List<ValidationFinanciere> findByDemandeIdOrderByDateDecisionDesc(Long demandeId);

    List<ValidationFinanciere> findAllByOrderByDateDecisionDesc();
}
