package com.reussite.app.config;

import com.reussite.app.service.StatistiquesBilanService;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class StatistiquesModelAdvice {

    private final StatistiquesBilanService statistiques;

    public StatistiquesModelAdvice(StatistiquesBilanService statistiques) {
        this.statistiques = statistiques;
    }

    @ModelAttribute
    public void ajouterSerieAuModele(Model model) {
        model.addAttribute("serieBilan", statistiques.calculer().serieActuelle());
    }
}