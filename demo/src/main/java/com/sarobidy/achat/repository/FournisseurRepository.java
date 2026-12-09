package com.sarobidy.achat.repository;

import com.sarobidy.achat.domain.Fournisseur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FournisseurRepository extends JpaRepository<Fournisseur, Long> {
    List<Fournisseur> findByActifTrueOrderByNomAsc();

    List<Fournisseur> findAllByOrderByNomAsc();

    long countByActifTrue();
}
