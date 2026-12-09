package com.sarobidy.achat.repository;

import com.sarobidy.achat.domain.Categorie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategorieRepository extends JpaRepository<Categorie, Long> {
    List<Categorie> findAllByOrderByLibelleAsc();
}
