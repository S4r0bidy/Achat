package com.sarobidy.achat.repository;

import com.sarobidy.achat.domain.DemandeAchat;
import com.sarobidy.achat.domain.StatutDemande;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface DemandeAchatRepository extends JpaRepository<DemandeAchat, Long> {
    List<DemandeAchat> findAllByOrderByDateCreationDesc();

    List<DemandeAchat> findByDemandeurIdOrderByDateCreationDesc(Long demandeurId);

    List<DemandeAchat> findByStatutOrderByDateCreationDesc(StatutDemande statut);

    List<DemandeAchat> findByStatutInOrderByDateCreationDesc(Collection<StatutDemande> statuts);

    long countByStatut(StatutDemande statut);

    long countByStatutIn(Collection<StatutDemande> statuts);

    boolean existsByReference(String reference);
}
