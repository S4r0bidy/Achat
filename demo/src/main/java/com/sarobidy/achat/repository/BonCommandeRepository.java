package com.sarobidy.achat.repository;

import com.sarobidy.achat.domain.BonCommande;
import com.sarobidy.achat.domain.StatutCommande;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface BonCommandeRepository extends JpaRepository<BonCommande, Long> {
    List<BonCommande> findAllByOrderByDateCreationDesc();

    List<BonCommande> findByStatutInOrderByDateCreationDesc(Collection<StatutCommande> statuts);

    List<BonCommande> findByDemandeId(Long demandeId);

    long countByStatutIn(Collection<StatutCommande> statuts);

    boolean existsByDemandeId(Long demandeId);

    boolean existsByReference(String reference);
}
