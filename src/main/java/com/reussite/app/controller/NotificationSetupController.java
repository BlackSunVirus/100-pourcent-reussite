package com.reussite.app.controller;

import com.reussite.app.dto.NotificationConfigDto;
import com.reussite.app.exception.FreeMobileApiException;
import com.reussite.app.model.NotificationConfig;
import com.reussite.app.repository.NotificationConfigRepository;
import com.reussite.app.service.NotificationService;
import com.reussite.app.service.WindowsDesktopService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/setup-notifications")
public class NotificationSetupController {

    private final NotificationConfigRepository configRepository;
    private final NotificationService notificationService;
    private final WindowsDesktopService windowsDesktopService;

    public NotificationSetupController(NotificationConfigRepository configRepository,
                                       NotificationService notificationService,
                                       WindowsDesktopService windowsDesktopService) {
        this.configRepository = configRepository;
        this.notificationService = notificationService;
        this.windowsDesktopService = windowsDesktopService;
    }

    @GetMapping
    public String showSetupForm(Model model) {
        if (!model.containsAttribute("configDto")) {
            NotificationConfigDto dto = configRepository.findConfig()
                    .map(c -> {
                        NotificationConfigDto existing = new NotificationConfigDto();
                        existing.setFreeMobileEnabled(c.isFreeMobileEnabled());
                        existing.setFreeUser(c.getFreeUser());
                        existing.setFreeApiKey(c.getFreeApiKey());
                        existing.setDiscordEnabled(c.isDiscordEnabled());
                        existing.setDiscordWebhookUrl(c.getDiscordWebhookUrl());
                        existing.setAutoStartWindows(c.isAutoStartEnabled());
                        return existing;
                    })
                    .orElse(new NotificationConfigDto());
            model.addAttribute("configDto", dto);
        }
        model.addAttribute("isConfigured", notificationService.isConfigured());
        return "setup-notifications";
    }


    @PostMapping("/test-sms")
    public String testSms(@ModelAttribute("configDto") NotificationConfigDto configDto, Model model) {
        model.addAttribute("isConfigured", notificationService.isConfigured());
        if (configDto.getFreeUser() == null || configDto.getFreeUser().isBlank() ||
                configDto.getFreeApiKey() == null || configDto.getFreeApiKey().isBlank()) {
            model.addAttribute("errorMessage", "Veuillez renseigner l'identifiant et la clé Free Mobile avant de tester.");
            return "setup-notifications";
        }

        try {
            notificationService.sendTestSms(configDto.getFreeUser(), configDto.getFreeApiKey());
            model.addAttribute("successMessage", "SMS de test envoyé ! N'oubliez pas d'enregistrer.");
        } catch (FreeMobileApiException e) {
            model.addAttribute("errorMessage", e.getMessage());
        }
        return "setup-notifications";
    }

    @PostMapping("/test-discord")
    public String testDiscord(@ModelAttribute("configDto") NotificationConfigDto configDto, Model model) {
        model.addAttribute("isConfigured", notificationService.isConfigured());
        if (configDto.getDiscordWebhookUrl() == null || configDto.getDiscordWebhookUrl().isBlank()) {
            model.addAttribute("errorMessage", "Veuillez renseigner l'URL du Webhook Discord avant de tester.");
            return "setup-notifications";
        }

        try {
            notificationService.sendTestDiscord(configDto.getDiscordWebhookUrl());
            model.addAttribute("successMessage", "Message de test envoyé sur Discord ! N'oubliez pas d'enregistrer.");
        } catch (FreeMobileApiException e) {
            model.addAttribute("errorMessage", e.getMessage());
        }
        return "setup-notifications";
    }

    @PostMapping("/save")
    public String saveConfig(@ModelAttribute("configDto") NotificationConfigDto configDto,
                             RedirectAttributes redirectAttributes,
                             Model model) {
        boolean freeValid = configDto.isFreeMobileEnabled()
                && configDto.getFreeUser() != null && !configDto.getFreeUser().isBlank()
                && configDto.getFreeApiKey() != null && !configDto.getFreeApiKey().isBlank();

        boolean discordValid = configDto.isDiscordEnabled()
                && configDto.getDiscordWebhookUrl() != null && !configDto.getDiscordWebhookUrl().isBlank();

        if (!freeValid && !discordValid) {
            model.addAttribute("isConfigured", notificationService.isConfigured());
            model.addAttribute("errorMessage", "Veuillez activer et remplir correctement au moins un canal (Free Mobile ou Discord).");
            return "setup-notifications";
        }

        NotificationConfig entity = new NotificationConfig();
        entity.setFreeMobileEnabled(freeValid);
        entity.setFreeUser(configDto.getFreeUser() != null ? configDto.getFreeUser().trim() : null);
        entity.setFreeApiKey(configDto.getFreeApiKey() != null ? configDto.getFreeApiKey().trim() : null);

        entity.setDiscordEnabled(discordValid);
        entity.setDiscordWebhookUrl(configDto.getDiscordWebhookUrl() != null ? configDto.getDiscordWebhookUrl().trim() : null);

        entity.setAutoStartEnabled(configDto.isAutoStartWindows());
        configRepository.save(entity);

        windowsDesktopService.configureWindowsAutoStart(configDto.isAutoStartWindows());

        redirectAttributes.addFlashAttribute("successMessage", "Configuration enregistrée avec succès !");
        return "redirect:/";
    }
}
