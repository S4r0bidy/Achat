package com.sarobidy.achat.repository;

import com.sarobidy.achat.domain.MouvementStock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MouvementStockRepository extends JpaRepository<MouvementStock, Long> {
    List<MouvementStock> findAllByOrderByDateMouvementDesc();

    List<MouvementStock> findByArticleIdOrderByDateMouvementDesc(Long articleId);
}
