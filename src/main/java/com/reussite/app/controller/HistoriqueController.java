package com.reussite.app.controller;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.reussite.app.model.Synthese;
import com.reussite.app.repository.SyntheseRepository;
import com.reussite.app.repository.TacheRepository;
import com.reussite.app.service.EtudiantService;

/** Page Historique : GET /historique?mois=2026-12&date=2026-12-07 (les deux sont facultatifs). */
@Controller
public class HistoriqueController {

    private final SyntheseRepository syntheses;
    private final TacheRepository taches;
    private final EtudiantService etudiantService;
    private final Clock horloge;

    public HistoriqueController(SyntheseRepository syntheses, TacheRepository taches,
                                EtudiantService etudiantService, Clock horloge) {
        this.syntheses = syntheses;
        this.taches = taches;
        this.etudiantService = etudiantService;
        this.horloge = horloge;
    }

    @GetMapping("/historique")
    public String historique(@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth mois,
                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                             Model model) {
        LocalDate aujourdhui = LocalDate.now(horloge);
        if (mois == null) mois = date != null ? YearMonth.from(date) : YearMonth.from(aujourdhui);

        List<Synthese> duMois = syntheses.findByDateSyntheseBetweenOrderByDateSynthese(mois.atDay(1), mois.atEndOfMonth());
        Set<LocalDate> joursAvecSynthese = duMois.stream().map(Synthese::getDateSynthese).collect(Collectors.toSet());
        YearMonth moisAffiche = mois;
        List<Map<String, Object>> articlesDuMois = articleDemo(aujourdhui).stream()
                .filter(article -> YearMonth.from((LocalDate) article.get("dateCreation")).equals(moisAffiche))
                .toList();
        Set<LocalDate> joursAvecArticle = articlesDuMois.stream()
                .map(article -> (LocalDate) article.get("dateCreation")).collect(Collectors.toSet());
        // "Objectif atteint" : au moins une tache realisee ce jour-la
        Set<LocalDate> joursObjectif = taches.findByDateRealisationBetweenOrderByIdAsc(mois.atDay(1), mois.atEndOfMonth())
                .stream().map(t -> t.getDateRealisation()).collect(Collectors.toSet());

        if (date == null) {
            date = duMois.stream().map(Synthese::getDateSynthese).filter(d -> !d.isAfter(aujourdhui))
                    .reduce((a, b) -> b)
                    .orElse(YearMonth.from(aujourdhui).equals(mois) ? aujourdhui : mois.atDay(1));
        }

        // Cases du calendrier : null avant le 1er du mois (semaine du lundi au dimanche)
        List<LocalDate> calendrier = new ArrayList<>();
        for (int i = 1; i < mois.atDay(1).getDayOfWeek().getValue(); i++) calendrier.add(null);
        for (int j = 1; j <= mois.lengthOfMonth(); j++) calendrier.add(mois.atDay(j));

        Synthese synthese = syntheses.findByDateSynthese(date).orElse(null);
        LocalDate dateSelectionnee = date;
        List<Map<String, Object>> articlesDuJour = articlesDuMois.stream()
                .filter(article -> dateSelectionnee.equals(article.get("dateCreation"))).toList();

        model.addAttribute("etudiant", etudiantService.courant());
        model.addAttribute("moisAffiche", mois);
        model.addAttribute("moisPrecedent", mois.minusMonths(1));
        model.addAttribute("moisSuivant", mois.plusMonths(1));
        model.addAttribute("calendrier", calendrier);
        model.addAttribute("joursAvecSynthese", joursAvecSynthese);
        model.addAttribute("joursAvecArticle", joursAvecArticle);
        model.addAttribute("joursObjectif", joursObjectif);
        model.addAttribute("dateDuJour", aujourdhui);
        model.addAttribute("dateSelectionnee", dateSelectionnee);
        model.addAttribute("synthese", synthese);
        model.addAttribute("articlesDuJour", articlesDuJour);
        model.addAttribute("tachesCreees", synthese == null ? List.of() : taches.findBySyntheseOrderByIdAsc(synthese));
        model.addAttribute("tachesRealisees", taches.findByDateRealisationBetweenOrderByIdAsc(dateSelectionnee, dateSelectionnee));
        return "historique";
    }

    private List<Map<String, Object>> articleDemo(LocalDate aujourdhui) {
        return List.of(Map.of(
                "titre", "Une méthode simple pour mieux retenir ses cours",
                "contenu", "J’ai testé les révisions espacées : revoir une notion un peu chaque jour m’aide à mieux la mémoriser.",
                "dateCreation", aujourdhui,
                "tags", List.of("Révisions", "Organisation")));
    }
}
