package com.reussite.app.service;


import com.reussite.app.exception.FreeMobileApiException;
import com.reussite.app.model.NotificationConfig;
import com.reussite.app.repository.NotificationConfigRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class FreeMobileNotificationService implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(FreeMobileNotificationService.class);
    private final RestClient restClient;
    private final NotificationConfigRepository configRepository;

    public FreeMobileNotificationService(RestClient freeMobileRestClient,
                                         NotificationConfigRepository configRepository) {
        this.restClient = freeMobileRestClient;
        this.configRepository = configRepository;
    }

    @Override
    public boolean isConfigured() {
        return configRepository.findById(1L)
                .map(c -> c.getFreeUser() != null && !c.getFreeUser().isBlank()
                        && c.getFreeApiKey() != null && !c.getFreeApiKey().isBlank())
                .orElse(false);
    }

    @Override
    public void sendNotification(String message) {
        NotificationConfig config = configRepository.findById(1L)
                .orElseThrow(() -> new FreeMobileApiException(400, "Notifications SMS non configurées."));
        executeSend(config.getFreeUser(), config.getFreeApiKey(), message);
    }

    @Override
    public void sendTestSms(String user, String apiKey) {
        // Mode simulation local pour les tests d'interface
        if ("00000000".equals(user.trim()) && "TEST_KEY".equals(apiKey.trim())) {
            log.info("[MODE SIMULATION] Envoi d'un faux SMS réussi pour l'utilisateur 00000000.");
            return;
        }

        String testMessage = "Test réussi ! Votre application desktop est bien connectée à votre compte Free Mobile.";
        executeSend(user, apiKey, testMessage);
    }

    private void executeSend(String user, String apiKey, String rawMessage) {
        // Permet aussi d'enregistrer et de tester les tâches planifiées en mode simulation
        if ("00000000".equals(user.trim()) && "TEST_KEY".equals(apiKey.trim())) {
            log.info("[MODE SIMULATION] SMS fictif envoyé : {}", rawMessage);
            return;
        }

        // Encodage UTF-8 explicite pour gérer les accents et sauts de ligne
        String encodedMsg = URLEncoder.encode(rawMessage, StandardCharsets.UTF_8);

        restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/sendmsg")
                        .queryParam("user", user.trim())
                        .queryParam("pass", apiKey.trim())
                        .queryParam("msg", encodedMsg)
                        .build(true)) // true = les paramètres sont déjà encodés
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    int code = response.getStatusCode().value();
                    throw mapFreeMobileError(code);
                })
                .toBodilessEntity();

        log.info("SMS envoyé avec succès via l'API Free Mobile.");
    }

    private FreeMobileApiException mapFreeMobileError(int statusCode) {
        return switch (statusCode) {
            case 400 ->
                    new FreeMobileApiException(400, "Un des paramètres obligatoires est manquant (identifiant, clé ou message).");
            case 402 ->
                    new FreeMobileApiException(402, "Trop de SMS ont été envoyés en trop peu de temps. Réessayez plus tard.");
            case 403 ->
                    new FreeMobileApiException(403, "Accès refusé : vérifiez votre identifiant, votre clé API ou activez l'option 'Notifications par SMS' dans votre Espace Abonné Free.");
            case 500 ->
                    new FreeMobileApiException(500, "Erreur interne côté serveur Free Mobile. Réessayez ultérieurement.");
            default ->
                    new FreeMobileApiException(statusCode, "Erreur inattendue de l'API Free Mobile (HTTP " + statusCode + ").");
        };
    }
}
