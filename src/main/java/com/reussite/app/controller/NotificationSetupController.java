package com.reussite.app.controller;

import com.reussite.app.dto.FreeMobileConfigDto;
import com.reussite.app.exception.FreeMobileApiException;
import com.reussite.app.model.NotificationConfig;
import com.reussite.app.repository.NotificationConfigRepository;
import com.reussite.app.service.NotificationService;
import com.reussite.app.service.WindowsDesktopService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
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
            FreeMobileConfigDto dto = configRepository.findById(1L)
                    .map(c -> {
                        FreeMobileConfigDto existing = new FreeMobileConfigDto();
                        existing.setFreeUser(c.getFreeUser());
                        existing.setFreeApiKey(c.getFreeApiKey());
                        existing.setAutoStartWindows(c.isAutoStartEnabled());
                        return existing;
                    })
                    .orElse(new FreeMobileConfigDto());
            model.addAttribute("configDto", dto);
        }
        model.addAttribute("isConfigured", notificationService.isConfigured());
        return "setup-notifications";
    }

    @PostMapping("/test")
    public String testSms(@Valid @ModelAttribute("configDto") FreeMobileConfigDto configDto,
                          BindingResult bindingResult,
                          Model model) {
        model.addAttribute("isConfigured", notificationService.isConfigured());

        if (bindingResult.hasErrors()) {
            return "setup-notifications";
        }

        try {
            notificationService.sendTestSms(configDto.getFreeUser(), configDto.getFreeApiKey());
            model.addAttribute("successMessage", "SMS de test envoyé ! Vérifiez votre téléphone puis cliquez sur Enregistrer.");
        } catch (FreeMobileApiException e) {
            model.addAttribute("errorMessage", "Échec du test (Code " + e.getStatusCode() + ") : " + e.getMessage());
        }

        return "setup-notifications";
    }

    @PostMapping("/save")
    public String saveConfig(@Valid @ModelAttribute("configDto") FreeMobileConfigDto configDto,
                             BindingResult bindingResult,
                             RedirectAttributes redirectAttributes,
                             Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isConfigured", notificationService.isConfigured());
            return "setup-notifications";
        }

        NotificationConfig entity = new NotificationConfig(
                configDto.getFreeUser().trim(),
                configDto.getFreeApiKey().trim(),
                configDto.isAutoStartWindows()
        );
        configRepository.save(entity);

        // Applique le paramètre de démarrage automatique Windows
        windowsDesktopService.configureWindowsAutoStart(configDto.isAutoStartWindows());

        redirectAttributes.addFlashAttribute("successMessage", "Configuration SMS enregistrée avec succès !");
        return "redirect:/";
    }
}
