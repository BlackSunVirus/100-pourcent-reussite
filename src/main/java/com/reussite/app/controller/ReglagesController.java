package com.reussite.app.controller;

import java.time.LocalTime;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.reussite.app.model.TypeQuestion;
import com.reussite.app.service.EtudiantService;
import com.reussite.app.service.QuestionService;

/** Page Reglages : compte + heure du rappel, questions du bilan. */
@Controller
public class ReglagesController {

    private final EtudiantService etudiantService;
    private final QuestionService questionService;

    public ReglagesController(EtudiantService etudiantService, QuestionService questionService) {
        this.etudiantService = etudiantService;
        this.questionService = questionService;
    }

    @GetMapping("/reglages")
    public String reglages(Model model) {
        model.addAttribute("etudiant", etudiantService.courant());
        model.addAttribute("questions", questionService.toutes());
        return "reglages";
    }

    @PostMapping("/reglages")
    public String enregistrer(@RequestParam String prenom, @RequestParam(required = false) String email,
                              @RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime heureSynthese,
                              RedirectAttributes redirect) {
        etudiantService.modifier(prenom, email, heureSynthese);
        redirect.addFlashAttribute("successMessage", "Réglages enregistrés.");
        return "redirect:/reglages";
    }

    @PostMapping("/reglages/questions/{id}/activer")
    public String activer(@PathVariable Long id) {
        questionService.activer(id, true);
        return "redirect:/reglages";
    }

    @PostMapping("/reglages/questions/{id}/desactiver")
    public String desactiver(@PathVariable Long id) {
        questionService.activer(id, false);
        return "redirect:/reglages";
    }

    @PostMapping("/reglages/questions")
    public String ajouter(@RequestParam String libelle, RedirectAttributes redirect) {
        try {
            questionService.ajouter(libelle, TypeQuestion.TEXTE);
            redirect.addFlashAttribute("successMessage", "Question ajoutée.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/reglages";
    }
}
