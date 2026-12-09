package com.sarobidy.achat.repository;

import com.sarobidy.achat.domain.Proforma;
import com.sarobidy.achat.domain.StatutProforma;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProformaRepository extends JpaRepository<Proforma, Long> {
    List<Proforma> findByConsultationIdOrderByMontantTtcAsc(Long consultationId);

    List<Proforma> findByConsultationId(Long consultationId);

    List<Proforma> findByStatutOrderByDateCreationDesc(StatutProforma statut);

    long countByStatut(StatutProforma statut);
}
