package com.sarobidy.achat.repository;

import com.sarobidy.achat.domain.Paiement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {
    List<Paiement> findAllByOrderByDateCreationDesc();

    boolean existsByReference(String reference);
}
