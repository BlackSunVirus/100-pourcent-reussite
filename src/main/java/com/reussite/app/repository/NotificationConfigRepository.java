package com.reussite.app.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reussite.app.model.NotificationConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

@Repository
public class NotificationConfigRepository {

    private static final Logger log = LoggerFactory.getLogger(NotificationConfigRepository.class);
    private final ObjectMapper objectMapper;
    private final Path configFilePath;

    public NotificationConfigRepository() {
        this.objectMapper = new ObjectMapper();
        // Stocké dans C:\Users\<Utilisateur>\.mon-app-desktop\notifications-config.json
        this.configFilePath = Paths.get(System.getProperty("user.home"), ".mon-app-desktop", "notifications-config.json");
    }

    public Optional<NotificationConfig> findConfig() {
        if (!Files.exists(configFilePath)) {
            return Optional.empty();
        }
        try {
            NotificationConfig config = objectMapper.readValue(configFilePath.toFile(), NotificationConfig.class);
            return Optional.ofNullable(config);
        } catch (IOException e) {
            log.error("Erreur lors de la lecture du fichier de configuration JSON", e);
            return Optional.empty();
        }
    }

    public void save(NotificationConfig config) {
        try {
            Files.createDirectories(configFilePath.getParent());
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(configFilePath.toFile(), config);
            log.info("Configuration sauvegardée dans : {}", configFilePath);
        } catch (IOException e) {
            throw new RuntimeException("Impossible d'enregistrer la configuration JSON", e);
        }
    }
}
