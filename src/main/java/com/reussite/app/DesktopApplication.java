package com.reussite.app;

import java.util.Arrays;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.reussite.app.service.RappelService;

@SpringBootApplication
@EnableScheduling
public class DesktopApplication {

    /** Argument passe par le Planificateur de taches Windows : envoie le rappel puis quitte. */
    public static final String ENVOYER_RAPPEL = "--envoyer-rappel";

    public static void main(String[] args) {
        if (Arrays.asList(args).contains(ENVOYER_RAPPEL)) {
            System.exit(envoyerRappelPuisQuitter(args));
        }
        // OBLIGATOIRE : désactiver le mode headless pour autoriser SystemTray et Desktop.browse()
        new SpringApplicationBuilder(DesktopApplication.class)
                .headless(false)
                .run(args);
    }

    /**
     * Mode "rappel" : pas de serveur web, pas d'icone, pas de navigateur.
     * Lit la meme base (~/.100-pourcent-reussite-desktop) et la config des notifications, envoie, puis quitte.
     * Code de sortie : 0 = envoye ou rien a envoyer, 1 = echec (visible dans le Planificateur de taches).
     */
    private static int envoyerRappelPuisQuitter(String[] args) {
        ConfigurableApplicationContext context = new SpringApplicationBuilder(DesktopApplication.class)
                .web(WebApplicationType.NONE)
                .headless(true)
                .properties("desktop.system-tray.enabled=false",
                        "desktop.open-browser-on-start=false",
                        "rappel.planificateur-interne=false",
                        "spring.main.banner-mode=off")
                .run(args);
        int code;
        try {
            context.getBean(RappelService.class).envoyerSiBesoin();
            code = 0;
        } catch (RuntimeException e) {
            System.err.println("Échec de l'envoi du rappel : " + e.getMessage());
            code = 1;
        }
        final int sortie = code;
        return SpringApplication.exit(context, () -> sortie);
    }
}
