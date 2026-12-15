package com.reussite.app.controller;

import com.reussite.app.dto.NotificationConfigDto;
import com.reussite.app.exception.NotificationDeliveryException;
import com.reussite.app.model.NotificationConfig;
import com.reussite.app.repository.NotificationConfigRepository;
import com.reussite.app.service.EtudiantService;
import com.reussite.app.service.NotificationService;
import com.reussite.app.service.QuestionService;
import com.reussite.app.service.WindowsDesktopService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/setup-notifications")
public class NotificationSetupController {

    private final NotificationConfigRepository configRepository;
    private final NotificationService notificationService;
    private final WindowsDesktopService windowsDesktopService;
    private final EtudiantService etudiantService;
    private final QuestionService questionService;

    public NotificationSetupController(NotificationConfigRepository configRepository,
                                       NotificationService notificationService,
                                       WindowsDesktopService windowsDesktopService,
                                       EtudiantService etudiantService,
                                       QuestionService questionService) {
        this.configRepository = configRepository;
        this.notificationService = notificationService;
        this.windowsDesktopService = windowsDesktopService;
        this.etudiantService = etudiantService;
        this.questionService = questionService;
    }

    /**
     * Le formulaire est poste depuis /setup-notifications (premiere configuration)
     * ou depuis l'onglet Notifications de /reglages (champ cache retour=reglages) :
     * on reaffiche la page d'ou il vient.
     */
    private String vue(String retour, Model model) {
        if ("reglages".equals(retour)) {
            model.addAttribute("etudiant", etudiantService.courant());
            model.addAttribute("questions", questionService.toutes());
            model.addAttribute("onglet", "notifications");
            return "reglages";
        }
        return "setup-notifications";
    }

    @GetMapping
    public String showSetupForm(Model model) {
        if (!model.containsAttribute("configDto")) {
            NotificationConfigDto dto = configRepository.findConfig()
                    .map(c -> {
                        NotificationConfigDto existing = new NotificationConfigDto();
                        existing.setEmailEnabled(c.isEmailEnabled());
                        existing.setEmailRecipient(c.getEmailRecipient());
                        existing.setDiscordEnabled(c.isDiscordEnabled());
                        existing.setDiscordWebhookUrl(c.getDiscordWebhookUrl());
                        existing.setAutoStartWindows(c.isAutoStartEnabled());
                        return existing;
                    })
                    .orElse(new NotificationConfigDto());
            model.addAttribute("configDto", dto);
        }
        model.addAttribute("isConfigured", notificationService.isConfigured());
        model.addAttribute("brevoConfigured", notificationService.isBrevoConfigured());
        return "setup-notifications";
    }


    @PostMapping("/test-email")
    public String testEmail(@Valid @ModelAttribute("configDto") NotificationConfigDto configDto,
                            BindingResult bindingResult,
                            @RequestParam(required = false) String retour,
                            Model model) {
        model.addAttribute("isConfigured", notificationService.isConfigured());
        model.addAttribute("brevoConfigured", notificationService.isBrevoConfigured());
        if (bindingResult.hasFieldErrors("emailRecipient") || configDto.getEmailRecipient() == null
                || configDto.getEmailRecipient().isBlank()) {
            model.addAttribute("errorMessage", "Saisissez une adresse e-mail valide avant de lancer le test.");
            return vue(retour, model);
        }

        try {
            notificationService.sendTestEmail(configDto.getEmailRecipient().trim());
            model.addAttribute("successMessage", "E-mail de test envoyé ! N'oubliez pas d'enregistrer.");
        } catch (NotificationDeliveryException e) {
            model.addAttribute("errorMessage", e.getMessage());
        }
        return vue(retour, model);
    }

    @PostMapping("/test-discord")
    public String testDiscord(@ModelAttribute("configDto") NotificationConfigDto configDto,
                              @RequestParam(required = false) String retour, Model model) {
        model.addAttribute("isConfigured", notificationService.isConfigured());
        model.addAttribute("brevoConfigured", notificationService.isBrevoConfigured());
        if (configDto.getDiscordWebhookUrl() == null || configDto.getDiscordWebhookUrl().isBlank()) {
            model.addAttribute("errorMessage", "Veuillez renseigner l'URL du Webhook Discord avant de tester.");
            return vue(retour, model);
        }

        try {
            notificationService.sendTestDiscord(configDto.getDiscordWebhookUrl());
            model.addAttribute("successMessage", "Message de test envoyé sur Discord ! N'oubliez pas d'enregistrer.");
        } catch (NotificationDeliveryException e) {
            model.addAttribute("errorMessage", e.getMessage());
        }
        return vue(retour, model);
    }

    @PostMapping("/save")
    public String saveConfig(@Valid @ModelAttribute("configDto") NotificationConfigDto configDto,
                             BindingResult bindingResult,
                             RedirectAttributes redirectAttributes,
                             @RequestParam(required = false) String retour,
                             Model model) {
        model.addAttribute("brevoConfigured", notificationService.isBrevoConfigured());

        if (configDto.isEmailEnabled() && (bindingResult.hasFieldErrors("emailRecipient")
                || configDto.getEmailRecipient() == null || configDto.getEmailRecipient().isBlank())) {
            model.addAttribute("isConfigured", notificationService.isConfigured());
            model.addAttribute("errorMessage", "Saisissez une adresse e-mail valide pour activer les notifications e-mail.");
            return vue(retour, model);
        }

        if (configDto.isEmailEnabled() && !notificationService.isBrevoConfigured()) {
            model.addAttribute("isConfigured", notificationService.isConfigured());
            model.addAttribute("errorMessage", "Brevo n'est pas configuré. Définissez BREVO_API_KEY et BREVO_SENDER_EMAIL, puis redémarrez l'application.");
            return vue(retour, model);
        }

        boolean discordValid = configDto.isDiscordEnabled()
                && configDto.getDiscordWebhookUrl() != null && !configDto.getDiscordWebhookUrl().isBlank();
        boolean emailValid = configDto.isEmailEnabled()
                && configDto.getEmailRecipient() != null && !configDto.getEmailRecipient().isBlank();

        if (configDto.isDiscordEnabled() && !discordValid) {
            model.addAttribute("isConfigured", notificationService.isConfigured());
            model.addAttribute("errorMessage", "Renseignez l'URL du Webhook Discord pour activer ce canal.");
            return vue(retour, model);
        }

        if (!emailValid && !discordValid) {
            model.addAttribute("isConfigured", notificationService.isConfigured());
            model.addAttribute("errorMessage", "Activez et configurez au moins un canal (e-mail ou Discord).");
            return vue(retour, model);
        }

        NotificationConfig entity = new NotificationConfig();
        entity.setEmailEnabled(emailValid);
        entity.setEmailRecipient(emailValid ? configDto.getEmailRecipient().trim() : null);

        entity.setDiscordEnabled(discordValid);
        entity.setDiscordWebhookUrl(configDto.getDiscordWebhookUrl() != null ? configDto.getDiscordWebhookUrl().trim() : null);

        entity.setAutoStartEnabled(configDto.isAutoStartWindows());
        configRepository.save(entity);

        windowsDesktopService.configureWindowsAutoStart(configDto.isAutoStartWindows());

        redirectAttributes.addFlashAttribute("successMessage", "Configuration enregistrée avec succès !");
        return "reglages".equals(retour) ? "redirect:/reglages?onglet=notifications" : "redirect:/";
    }
}
