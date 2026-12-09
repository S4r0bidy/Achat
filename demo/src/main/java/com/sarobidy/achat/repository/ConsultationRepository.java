package com.sarobidy.achat.repository;

import com.sarobidy.achat.domain.Consultation;
import com.sarobidy.achat.domain.StatutConsultation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConsultationRepository extends JpaRepository<Consultation, Long> {
    List<Consultation> findAllByOrderByDateCreationDesc();

    List<Consultation> findByStatutOrderByDateCreationDesc(StatutConsultation statut);

    List<Consultation> findByDemandeId(Long demandeId);

    long countByStatut(StatutConsultation statut);
}
