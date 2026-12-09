package com.sarobidy.achat.repository;

import com.sarobidy.achat.domain.AffectationPaiement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface AffectationPaiementRepository extends JpaRepository<AffectationPaiement, Long> {

    List<AffectationPaiement> findByFactureId(Long factureId);

    @Query("select coalesce(sum(a.montant), 0) from AffectationPaiement a where a.facture.id = :factureId")
    BigDecimal sommeAffectee(@Param("factureId") Long factureId);
}
