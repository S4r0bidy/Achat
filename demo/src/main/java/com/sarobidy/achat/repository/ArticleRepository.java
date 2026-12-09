package com.sarobidy.achat.repository;

import com.sarobidy.achat.domain.Article;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ArticleRepository extends JpaRepository<Article, Long> {
    List<Article> findAllByOrderByDesignationAsc();

    List<Article> findByActifTrueOrderByDesignationAsc();

    List<Article> findByStockDisponibleGreaterThanOrderByDesignationAsc(java.math.BigDecimal seuil);
}
