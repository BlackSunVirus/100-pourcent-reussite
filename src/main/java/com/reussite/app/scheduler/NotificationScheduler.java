package com.reussite.app.scheduler;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.reussite.app.service.EtudiantService;
import com.reussite.app.service.RappelService;

/**
 * Planificateur INTERNE (l'appli doit rester ouverte). Desactive par defaut :
 * le rappel est envoye par le Planificateur de taches Windows ("--envoyer-rappel"),
 * meme quand l'appli est fermee. Pour le reactiver : rappel.planificateur-interne=true.
 * (Ne pas activer les deux, sinon le rappel part deux fois.)
 */
@Component
@ConditionalOnProperty(name = "rappel.planificateur-interne", havingValue = "true")
public class NotificationScheduler {

    private static final Logger log = LoggerFactory.getLogger(NotificationScheduler.class);
    private static final long MINUTES_AVANT_NOUVEL_ESSAI = 5;

    private final RappelService rappelService;
    private final EtudiantService etudiantService;
    private final Clock clock;
    private LocalDate lastReminderDate;
    private LocalDateTime lastFailure;

    public NotificationScheduler(RappelService rappelService, EtudiantService etudiantService, Clock clock) {
        this.rappelService = rappelService;
        this.etudiantService = etudiantService;
        this.clock = clock;
    }

    /** Chaque minute : envoie le rappel une fois par jour, des que l'heure du rappel (Reglages) est passee. */
    @Scheduled(cron = "0 * * * * *")
    public synchronized void sendDailyReminders() {
        LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.MINUTES);
        LocalDate today = now.toLocalDate();
        if (today.equals(lastReminderDate)) return;

        LocalTime reminderTime = etudiantService.courant().getHeureSynthese().truncatedTo(ChronoUnit.MINUTES);
        if (now.toLocalTime().isBefore(reminderTime)) return;
        if (lastFailure != null && now.isBefore(lastFailure.plusMinutes(MINUTES_AVANT_NOUVEL_ESSAI))) return;

        try {
            if (rappelService.envoyerSiBesoin() != RappelService.Resultat.NON_CONFIGURE) {
                lastReminderDate = today;
            }
            lastFailure = null;
        } catch (RuntimeException e) {
            lastFailure = now;
            log.error("Échec lors de l'envoi du rappel du soir, nouvel essai dans {} min.", MINUTES_AVANT_NOUVEL_ESSAI, e);
        }
    }
}
