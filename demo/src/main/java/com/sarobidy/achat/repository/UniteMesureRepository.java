package com.sarobidy.achat.repository;

import com.sarobidy.achat.domain.UniteMesure;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UniteMesureRepository extends JpaRepository<UniteMesure, Long> {
    List<UniteMesure> findAllByOrderByLibelleAsc();
}
