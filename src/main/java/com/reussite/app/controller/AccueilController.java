package com.reussite.app.controller;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.reussite.app.dto.SyntheseForm;
import com.reussite.app.model.Confiance;
import com.reussite.app.model.Etudiant;
import com.reussite.app.model.Question;
import com.reussite.app.service.DatesFr;
import com.reussite.app.service.EtudiantService;
import com.reussite.app.service.JourSemaine;
import com.reussite.app.service.QuestionService;
import com.reussite.app.service.SyntheseService;
import com.reussite.app.service.TacheService;

/**
 * Page d'accueil "Aujourd'hui" : bilan du soir (synthese, questions actives choisies dans
 * les Reglages), taches a reviser et semaine.
 */
@Controller
public class AccueilController {

    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH:mm");

    private final SyntheseService syntheseService;
    private final TacheService tacheService;
    private final QuestionService questionService;
    private final EtudiantService etudiantService;
    private final Clock horloge;

    public AccueilController(SyntheseService syntheseService, TacheService tacheService,
                             QuestionService questionService, EtudiantService etudiantService, Clock horloge) {
        this.syntheseService = syntheseService;
        this.tacheService = tacheService;
        this.questionService = questionService;
        this.etudiantService = etudiantService;
        this.horloge = horloge;
    }

    @GetMapping("/")
    public String accueil(Model model) {
        LocalDate aujourdhui = LocalDate.now(horloge);
        model.addAttribute("syntheseForm", syntheseService.formulairePour(aujourdhui));
        model.addAttribute("erreurs", Map.of());
        remplirPage(model, aujourdhui, questionService.actives());
        return "accueil";
    }

    @PostMapping("/synthese")
    public String enregistrer(@ModelAttribute("syntheseForm") SyntheseForm form, Model model, RedirectAttributes redirect) {
        LocalDate aujourdhui = LocalDate.now(horloge);
        List<Question> questions = questionService.actives();

        Map<Long, String> erreurs = syntheseService.verifier(form, questions);
        if (!erreurs.isEmpty()) {
            model.addAttribute("erreurs", erreurs);
            remplirPage(model, aujourdhui, questions);
            return "accueil";
        }
        boolean modification = syntheseService.syntheseDu(aujourdhui).isPresent();
        syntheseService.enregistrer(aujourdhui, form);
        redirect.addFlashAttribute("successMessage", modification
                ? "Ton bilan a été mis à jour."
                : "Bilan enregistré, bonne soirée " + etudiantService.courant().getPrenom() + " !");
        return "redirect:/";
    }

    @PostMapping("/taches/{id}/realisee")
    public String realiserTache(@PathVariable Long id) {
        tacheService.realiser(id, LocalDate.now(horloge));
        return "redirect:/#taches";
    }

    private void remplirPage(Model model, LocalDate aujourdhui, List<Question> questions) {
        Etudiant etudiant = etudiantService.courant();
        List<JourSemaine> semaine = tacheService.semaine(aujourdhui);
        Map<?, ?> erreurs = (Map<?, ?>) model.getAttribute("erreurs");

        model.addAttribute("page", "aujourdhui");
        model.addAttribute("etudiant", etudiant);
        model.addAttribute("prenom", etudiant.getPrenom());
        model.addAttribute("initiales", etudiant.getInitiales());
        model.addAttribute("heureRappel", HEURE.format(etudiant.getHeureSynthese()));
        model.addAttribute("dateDuJour", aujourdhui);
        model.addAttribute("dateDuJourTexte", DatesFr.jourLong(aujourdhui));
        model.addAttribute("jourCourt", DatesFr.jourNumero(aujourdhui));
        model.addAttribute("serie", syntheseService.serieDeSoirs(aujourdhui));
        model.addAttribute("dejaRempli", syntheseService.syntheseDu(aujourdhui).isPresent());
        model.addAttribute("questions", questions);
        model.addAttribute("erreurGenerale", erreurs.get(SyntheseService.ERREUR_GENERALE));
        model.addAttribute("confiances", Confiance.values());
        model.addAttribute("tachesAFaire", tacheService.aFaire());
        model.addAttribute("faitesSemaine", tacheService.realiseesCetteSemaine(aujourdhui));
        model.addAttribute("semaine", semaine);
        model.addAttribute("periodeSemaine", DatesFr.periode(semaine.get(0).date(), semaine.get(6).date()));
    }
}
