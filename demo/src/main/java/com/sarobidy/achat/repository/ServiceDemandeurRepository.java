package com.sarobidy.achat.repository;

import com.sarobidy.achat.domain.ServiceDemandeur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceDemandeurRepository extends JpaRepository<ServiceDemandeur, Long> {
    List<ServiceDemandeur> findByActifTrueOrderByLibelleAsc();

    List<ServiceDemandeur> findAllByOrderByLibelleAsc();
}
