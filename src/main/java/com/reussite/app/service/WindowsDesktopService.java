package com.reussite.app.service;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class WindowsDesktopService {

    private static final Logger log = LoggerFactory.getLogger(WindowsDesktopService.class);
    private static final String APP_NAME = "MonApplicationDesktop";

    private final ConfigurableApplicationContext context;
    private final String appUrl;
    private final boolean systemTrayEnabled;
    private final boolean openBrowserOnStart;

    public WindowsDesktopService(ConfigurableApplicationContext context,
                                 @Value("${server.port:8080}") int serverPort,
                                 @Value("${desktop.system-tray.enabled:true}") boolean systemTrayEnabled,
                                 @Value("${desktop.open-browser-on-start:true}") boolean openBrowserOnStart) {
        this.context = context;
        this.appUrl = "http://localhost:" + serverPort;
        this.systemTrayEnabled = systemTrayEnabled;
        this.openBrowserOnStart = openBrowserOnStart;
    }

    /**
     * Se déclenche une fois que Tomcat et Spring Boot sont complètement démarrés.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        if (systemTrayEnabled) {
            setupSystemTray();
        }
        if (openBrowserOnStart) {
            openBrowser(appUrl);
        }
    }

    private void setupSystemTray() {
        if (!SystemTray.isSupported()) {
            log.warn("SystemTray non supporté sur cet environnement.");
            return;
        }

        try {
            SystemTray tray = SystemTray.getSystemTray();
            Image image = loadTrayImage();

            PopupMenu popup = new PopupMenu();

            MenuItem openItem = new MenuItem("Ouvrir l'application");
            openItem.addActionListener(e -> openBrowser(appUrl));

            MenuItem settingsItem = new MenuItem("Paramètres des notifications");
            settingsItem.addActionListener(e -> openBrowser(appUrl + "/setup-notifications"));

            MenuItem exitItem = new MenuItem("Quitter proprement");
            exitItem.addActionListener(e -> shutdownApplication());

            popup.add(openItem);
            popup.add(settingsItem);
            popup.addSeparator();
            popup.add(exitItem);

            TrayIcon trayIcon = new TrayIcon(image, APP_NAME + " (En arrière-plan)", popup);
            trayIcon.setImageAutoSize(true);
            // Double-clic sur l'icône ouvre l'application
            trayIcon.addActionListener(e -> openBrowser(appUrl));

            tray.add(trayIcon);
            log.info("Icône ajoutée dans la zone de notification Windows.");
        } catch (Exception e) {
            log.error("Impossible d'initialiser le SystemTray", e);
        }
    }

    private Image loadTrayImage() {
        try {
            ClassPathResource resource = new ClassPathResource("static/images/tray-icon.png");
            if (resource.exists()) {
                return ImageIO.read(resource.getInputStream());
            }
        } catch (IOException ignored) {
        }

        // Fallback : génère un carré bleu 16x16 si l'icône n'est pas encore fournie
        BufferedImage fallback = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = fallback.createGraphics();
        g.setColor(new Color(13, 110, 253));
        g.fillOval(1, 1, 14, 14);
        g.dispose();
        return fallback;
    }

    public void openBrowser(String url) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
            } else {
                // Fallback spécifique Windows
                Runtime.getRuntime().exec(new String[]{"rundll32", "url.dll,FileProtocolHandler", url});
            }
        } catch (Exception e) {
            log.error("Impossible d'ouvrir le navigateur sur {}", url, e);
        }
    }

    /**
     * Configure ou supprime le lancement automatique au démarrage de Windows via le Registre Utilisateur (HKCU).
     * Aucun droit administrateur requis.
     */
    public void configureWindowsAutoStart(boolean enable) {
        if (!System.getProperty("os.name").toLowerCase().contains("win")) {
            return;
        }

        try {
            String registryKey = "HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Run";
            if (enable) {
                // Récupère le chemin exact de l'exécutable généré par jpackage
                String exePath = ProcessHandle.current().info().command().orElse(null);
                if (exePath != null && exePath.endsWith(".exe") && !exePath.endsWith("java.exe")) {
                    String command = String.format("reg add \"%s\" /v \"%s\" /t REG_SZ /d \"\\\"%s\\\"\" /f",
                            registryKey, APP_NAME, exePath);
                    Runtime.getRuntime().exec(command);
                    log.info("Démarrage automatique Windows activé pour : {}", exePath);
                } else {
                    log.warn("Mode développement détecté (pas de .exe jpackage) : écriture registre ignorée.");
                }
            } else {
                String command = String.format("reg delete \"%s\" /v \"%s\" /f", registryKey, APP_NAME);
                Runtime.getRuntime().exec(command);
                log.info("Démarrage automatique Windows désactivé.");
            }
        } catch (IOException e) {
            log.error("Erreur lors de la modification du démarrage automatique Windows", e);
        }
    }

    public void shutdownApplication() {
        log.info("Arrêt propre de l'application demandé par l'utilisateur.");
        int exitCode = SpringApplication.exit(context, () -> 0);
        System.exit(exitCode);
    }
}
