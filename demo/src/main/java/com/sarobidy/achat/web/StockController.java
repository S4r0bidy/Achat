package com.sarobidy.achat.web;

import com.sarobidy.achat.repository.ArticleRepository;
import com.sarobidy.achat.repository.MouvementStockRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class StockController {

    private final ArticleRepository articles;
    private final MouvementStockRepository mouvements;

    public StockController(ArticleRepository articles, MouvementStockRepository mouvements) {
        this.articles = articles;
        this.mouvements = mouvements;
    }

    @GetMapping("/stock")
    public String stock(Model model) {
        model.addAttribute("articles", articles.findAllByOrderByDesignationAsc());
        model.addAttribute("mouvements", mouvements.findAllByOrderByDateMouvementDesc().stream().limit(50).toList());
        return "stock";
    }
}
