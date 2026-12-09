package com.sarobidy.achat.service;

import com.sarobidy.achat.domain.*;
import com.sarobidy.achat.repository.ArticleRepository;
import com.sarobidy.achat.repository.MouvementStockRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Tous les mouvements de stock passent par ce service (tracabilite et controle). */
@Service
public class StockService {

    private final ArticleRepository articles;
    private final MouvementStockRepository mouvements;

    public StockService(ArticleRepository articles, MouvementStockRepository mouvements) {
        this.articles = articles;
        this.mouvements = mouvements;
    }

    @Transactional
    public void sortirPourDemande(Article article, BigDecimal quantite, String reference, Utilisateur auteur) {
        if (quantite.signum() <= 0) {
            return;
        }
        if (quantite.compareTo(article.getStockDisponible()) > 0) {
            throw new MetierException("Stock insuffisant pour " + article.getDesignation());
        }
        article.setStockDisponible(article.getStockDisponible().subtract(quantite));
        articles.save(article);
        mouvements.save(new MouvementStock(article, TypeMouvementStock.SORTIE_STOCK, quantite,
                TypeDocument.DEMANDE, reference, auteur));
    }

    @Transactional
    public void entrerEnStock(Article article, BigDecimal quantite, TypeDocument type, String reference, Utilisateur auteur) {
        if (quantite.signum() <= 0) {
            return;
        }
        article.setStockDisponible(article.getStockDisponible().add(quantite));
        articles.save(article);
        mouvements.save(new MouvementStock(article, TypeMouvementStock.ENTREE_STOCK, quantite, type, reference, auteur));
    }

    @Transactional
    public void entrerEnQuarantaine(Article article, BigDecimal quantite, String reference, Utilisateur auteur) {
        if (quantite.signum() <= 0) {
            return;
        }
        article.setStockQuarantaine(article.getStockQuarantaine().add(quantite));
        articles.save(article);
        mouvements.save(new MouvementStock(article, TypeMouvementStock.ENTREE_QUARANTAINE, quantite,
                TypeDocument.RECEPTION, reference, auteur));
    }

    @Transactional
    public void transfererDepuisQuarantaine(Article article, BigDecimal quantite, String reference, Utilisateur auteur) {
        if (quantite.signum() <= 0) {
            throw new MetierException("La quantite transferee doit etre positive");
        }
        if (quantite.compareTo(article.getStockQuarantaine()) > 0) {
            throw new MetierException("La quantite transferee depasse le stock de quarantaine disponible");
        }
        article.setStockQuarantaine(article.getStockQuarantaine().subtract(quantite));
        article.setStockDisponible(article.getStockDisponible().add(quantite));
        articles.save(article);
        mouvements.save(new MouvementStock(article, TypeMouvementStock.SORTIE_QUARANTAINE, quantite,
                TypeDocument.SURPLUS, reference, auteur));
        mouvements.save(new MouvementStock(article, TypeMouvementStock.ENTREE_STOCK, quantite,
                TypeDocument.SURPLUS, reference, auteur));
    }

    @Transactional
    public void retourFournisseur(Article article, BigDecimal quantite, String reference, Utilisateur auteur) {
        if (quantite.signum() <= 0) {
            return;
        }
        if (quantite.compareTo(article.getStockQuarantaine()) > 0) {
            throw new MetierException("La quantite retournee depasse le stock de quarantaine");
        }
        article.setStockQuarantaine(article.getStockQuarantaine().subtract(quantite));
        articles.save(article);
        mouvements.save(new MouvementStock(article, TypeMouvementStock.RETOUR_FOURNISSEUR, quantite,
                TypeDocument.SURPLUS, reference, auteur));
    }

    public static BigDecimal nul(BigDecimal valeur) {
        return valeur == null ? BigDecimal.ZERO : valeur.setScale(2, RoundingMode.HALF_UP);
    }
}
