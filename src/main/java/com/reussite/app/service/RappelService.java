package com.reussite.app.service;

import java.time.Clock;
import java.time.LocalDate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.reussite.app.model.Etudiant;

/**
 * Envoi du rappel du soir (e-mail Brevo et/ou Discord).
 * Appele par le Planificateur de taches Windows via "--envoyer-rappel" (voir DesktopApplication),
 * ou par NotificationScheduler si le planificateur interne est active.
 */
@Service
public class RappelService {

    public enum Resultat { ENVOYE, BILAN_DEJA_REMPLI, NON_CONFIGURE }

    private static final Logger log = LoggerFactory.getLogger(RappelService.class);

    private final NotificationService notificationService;
    private final EtudiantService etudiantService;
    private final SyntheseService syntheseService;
    private final TacheService tacheService;
    private final Clock clock;

    public RappelService(NotificationService notificationService, EtudiantService etudiantService,
                         SyntheseService syntheseService, TacheService tacheService, Clock clock) {
        this.notificationService = notificationService;
        this.etudiantService = etudiantService;
        this.syntheseService = syntheseService;
        this.tacheService = tacheService;
        this.clock = clock;
    }

    /**
     * Envoie le rappel maintenant, sauf si aucun canal n'est configure ou si le bilan du jour est deja rempli.
     * @throws RuntimeException si l'envoi echoue (reseau, Brevo, Discord...)
     */
    public Resultat envoyerSiBesoin() {
        if (!notificationService.isConfigured()) {
            log.warn("Rappel non envoyé : aucun canal de notification configuré.");
            return Resultat.NON_CONFIGURE;
        }
        if (syntheseService.syntheseDu(LocalDate.now(clock)).isPresent()) {
            log.info("Rappel non envoyé : le bilan du jour est déjà enregistré.");
            return Resultat.BILAN_DEJA_REMPLI;
        }
        Etudiant etudiant = etudiantService.courant();
        notificationService.sendNotification(message(etudiant.getPrenom(), tacheService.aFaire().size()));
        log.info("Rappel du soir envoyé à {}.", etudiant.getPrenom());
        return Resultat.ENVOYE;
    }

    static String message(String prenom, int openTaskCount) {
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
