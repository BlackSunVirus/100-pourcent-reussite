package com.reussite.app.scheduler;

import com.reussite.app.model.Etudiant;
import com.reussite.app.service.EtudiantService;
import com.reussite.app.service.NotificationService;
import com.reussite.app.service.SyntheseService;
import com.reussite.app.service.TacheService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

@Component
public class NotificationScheduler {

    private static final Logger log = LoggerFactory.getLogger(NotificationScheduler.class);

    private final NotificationService notificationService;
    private final EtudiantService etudiantService;
    private final SyntheseService syntheseService;
    private final TacheService tacheService;
    private final Clock clock;
    private LocalDate lastReminderDate;

    public NotificationScheduler(NotificationService notificationService,
                                 EtudiantService etudiantService,
                                 SyntheseService syntheseService,
                                 TacheService tacheService,
                                 Clock clock) {
        this.notificationService = notificationService;
        this.etudiantService = etudiantService;
        this.syntheseService = syntheseService;
        this.tacheService = tacheService;
        this.clock = clock;
    }

    @Scheduled(cron = "0 * * * * *")
    public synchronized void sendDailyReminders() {
        LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.MINUTES);
        LocalDate today = now.toLocalDate();

        if (today.equals(lastReminderDate) || !notificationService.isConfigured()) {
            return;
        }

        Etudiant etudiant = etudiantService.courant();
        LocalTime reminderTime = etudiant.getHeureSynthese().truncatedTo(ChronoUnit.MINUTES);
        if (!now.toLocalTime().equals(reminderTime)) {
            return;
        }

        lastReminderDate = today;
        try {
            if (syntheseService.syntheseDu(today).isPresent()) {
                log.info("Rappel du soir ignoré : le bilan du jour est déjà enregistré.");
                return;
            }

            int openTaskCount = tacheService.aFaire().size();
            String message = buildReminderMessage(etudiant.getPrenom(), openTaskCount);
            notificationService.sendNotification(message);
            log.info("Rappel du soir envoyé à {}.", etudiant.getPrenom());
        } catch (RuntimeException e) {
            log.error("Échec lors de l'envoi du rappel du soir.", e);
        }
    }

    private String buildReminderMessage(String prenom, int openTaskCount) {
        StringBuilder message = new StringBuilder("Bonsoir ")
                .append(prenom)
                .append(" ! Pense à compléter ton bilan du soir.");

        if (openTaskCount == 0) {
            message.append(" Aucune tâche à réviser pour le moment.");
        } else {
            message.append(" Il te reste ")
                    .append(openTaskCount)
                    .append(openTaskCount == 1 ? " tâche" : " tâches")
                    .append(" à réviser.");
        }
        return message.toString();
    }
}
