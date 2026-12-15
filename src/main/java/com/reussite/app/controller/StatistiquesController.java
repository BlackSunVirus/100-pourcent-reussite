package com.reussite.app.controller;

import com.reussite.app.service.EtudiantService;
import com.reussite.app.service.StatistiquesBilanService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class StatistiquesController {

    private final StatistiquesBilanService statistiques;
    private final EtudiantService etudiantService;

    public StatistiquesController(StatistiquesBilanService statistiques, EtudiantService etudiantService) {
        this.statistiques = statistiques;
        this.etudiantService = etudiantService;
    }

    @GetMapping("/statistiques")
    public String statistiques(Model model) {
        model.addAttribute("statistiques", statistiques.calculer());
        model.addAttribute("etudiant", etudiantService.courant());
        return "statistiques";
    }
}