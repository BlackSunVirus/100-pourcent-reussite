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

import com.reussite.app.dto.NotificationConfigDto;
import com.reussite.app.model.TypeQuestion;
import com.reussite.app.repository.NotificationConfigRepository;
import com.reussite.app.service.EtudiantService;
import com.reussite.app.service.NotificationService;
import com.reussite.app.service.QuestionService;
import com.reussite.app.service.TagService;

/**
 * Page Reglages, deux onglets : /reglages (profil, heure du rappel, questions)
 * et /reglages?onglet=notifications (e-mail Brevo, Discord, demarrage Windows).
 * Le formulaire Notifications est traite par NotificationSetupController (champ cache retour=reglages).
 */
@Controller
public class ReglagesController {

    private final EtudiantService etudiantService;
    private final QuestionService questionService;
    private final NotificationService notificationService;
    private final NotificationConfigRepository configRepository;
    private final TagService tagService;

    public ReglagesController(EtudiantService etudiantService, QuestionService questionService,
                              NotificationService notificationService, NotificationConfigRepository configRepository,
                              TagService tagService) {
        this.etudiantService = etudiantService;
        this.questionService = questionService;
        this.notificationService = notificationService;
        this.configRepository = configRepository;
        this.tagService = tagService;
    }

    @GetMapping("/reglages")
    public String reglages(@RequestParam(required = false) String onglet, Model model) {
        model.addAttribute("onglet", "notifications".equals(onglet) ? "notifications" : "reglages");
        model.addAttribute("etudiant", etudiantService.courant());
        model.addAttribute("questions", questionService.toutes());
        model.addAttribute("tags", tagService.tous());
        if (!model.containsAttribute("configDto")) {
            NotificationConfigDto dto = new NotificationConfigDto();
            configRepository.findConfig().ifPresent(c -> {
                dto.setEmailEnabled(c.isEmailEnabled());
                dto.setEmailRecipient(c.getEmailRecipient());
                dto.setDiscordEnabled(c.isDiscordEnabled());
                dto.setDiscordWebhookUrl(c.getDiscordWebhookUrl());
                dto.setAutoStartWindows(c.isAutoStartEnabled());
            });
            model.addAttribute("configDto", dto);
        }
        model.addAttribute("isConfigured", notificationService.isConfigured());
        model.addAttribute("brevoConfigured", notificationService.isBrevoConfigured());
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

    @PostMapping("/reglages/tags/{id}/supprimer")
    public String supprimerTag(@PathVariable Long id, RedirectAttributes redirect) {
        tagService.supprimer(id).ifPresentOrElse(
                articles -> redirect.addFlashAttribute("successMessage", articles == 0
                        ? "Tag supprimé."
                        : "Tag supprimé et retiré de " + articles + (articles == 1 ? " article." : " articles.")),
                () -> redirect.addFlashAttribute("errorMessage", "Ce tag n’existe plus."));
        return "redirect:/reglages";
    }
}
