package com.sarobidy.achat.repository;

import com.sarobidy.achat.domain.Facture;
import com.sarobidy.achat.domain.StatutFacture;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface FactureRepository extends JpaRepository<Facture, Long> {
    List<Facture> findAllByOrderByDateCreationDesc();

    List<Facture> findByStatutOrderByDateCreationDesc(StatutFacture statut);

    boolean existsByFournisseurIdAndNumeroFournisseurIgnoreCase(Long fournisseurId, String numeroFournisseur);

    List<Facture> findByStatutInAndDateEcheanceBefore(List<StatutFacture> statuts, LocalDate date);

    long countByStatut(StatutFacture statut);

    boolean existsByReference(String reference);
}
