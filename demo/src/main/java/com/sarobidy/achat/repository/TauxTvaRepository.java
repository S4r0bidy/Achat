package com.sarobidy.achat.repository;

import com.sarobidy.achat.domain.TauxTva;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TauxTvaRepository extends JpaRepository<TauxTva, Long> {
    List<TauxTva> findByActifTrueOrderByTauxAsc();

    List<TauxTva> findAllByOrderByTauxAsc();
}
