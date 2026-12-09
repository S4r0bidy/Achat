package com.sarobidy.achat.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccesController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/acces-refuse")
    public String accesRefuse() {
        return "erreur";
    }
}
