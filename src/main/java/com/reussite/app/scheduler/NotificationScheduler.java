package com.reussite.app.scheduler;


import com.reussite.app.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class NotificationScheduler {

    private static final Logger log = LoggerFactory.getLogger(NotificationScheduler.class);
    private final NotificationService notificationService;

    public NotificationScheduler(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**
     * Exemple : Vérification quotidienne à 09h00 du lundi au vendredi.
     * Tes collègues peuvent injecter leurs repositories ici pour vérifier les tâches en retard.
     */
    @Scheduled(cron = "0 0 9 * * MON-FRI")
    public void sendDailyReminders() {
        if (!notificationService.isConfigured()) {
            log.debug("Rappel ignoré : module SMS non configuré.");
            return;
        }

        try {
            // TODO : Appeler le service métier des collègues pour récupérer les rappels du jour
            // List<Tache> tachesUrgentes = tacheService.findUrgentTasks();
            // if (!tachesUrgentes.isEmpty()) { ... }
            log.info("Vérification des rappels planifiés exécutée.");
        } catch (Exception e) {
            log.error("Échec lors de l'envoi du rappel SMS planifié : {}", e.getMessage());
        }
    }
}
