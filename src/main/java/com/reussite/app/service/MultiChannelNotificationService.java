package com.reussite.app.service;

import com.reussite.app.exception.FreeMobileApiException;
import com.reussite.app.model.NotificationConfig;
import com.reussite.app.repository.NotificationConfigRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Service
public class MultiChannelNotificationService implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(MultiChannelNotificationService.class);
    private final RestClient freeMobileRestClient;
    private final RestClient genericRestClient;
    private final NotificationConfigRepository configRepository;

    public MultiChannelNotificationService(RestClient freeMobileRestClient,
                                           NotificationConfigRepository configRepository) {
        this.freeMobileRestClient = freeMobileRestClient;
        this.genericRestClient = RestClient.create();
        this.configRepository = configRepository;
    }

    @Override
    public boolean isConfigured() {
        return configRepository.findConfig()
                .map(NotificationConfig::isAtLeastOneChannelConfigured)
                .orElse(false);
    }

    @Override
    public void sendNotification(String message) {
        NotificationConfig config = configRepository.findConfig()
                .orElseThrow(() -> new FreeMobileApiException(400, "Aucun canal de notification configuré."));

        if (config.isFreeMobileEnabled()) {
            executeFreeMobileSend(config.getFreeUser(), config.getFreeApiKey(), message);
        }
        if (config.isDiscordEnabled()) {
            executeDiscordSend(config.getDiscordWebhookUrl(), message);
        }
    }

    @Override
    public void sendTestSms(String user, String apiKey) {
        if (isFakeFreeMobile(user, apiKey)) {
            log.info("[SIMULATION FREE MOBILE] SMS de test envoyé.");
            return;
        }
        executeFreeMobileSend(user, apiKey, "Test réussi ! Votre application Ma journée d'étude est bien connectée à Free Mobile.");
    }

    @Override
    public void sendTestDiscord(String webhookUrl) {
        if (isFakeDiscordUrl(webhookUrl)) {
            log.info("[SIMULATION DISCORD] Message de test envoyé.");
            return;
        }
        executeDiscordSend(webhookUrl, "✅ **Test réussi !** Votre application **Ma journée d'étude** est bien connectée à ce salon Discord.");
    }

    private void executeFreeMobileSend(String user, String apiKey, String rawMessage) {
        if (isFakeFreeMobile(user, apiKey)) {
            log.info("[SIMULATION FREE MOBILE] SMS envoyé : {}", rawMessage);
            return;
        }

        String encodedMsg = URLEncoder.encode(rawMessage, StandardCharsets.UTF_8);
        freeMobileRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/sendmsg")
                        .queryParam("user", user.trim())
                        .queryParam("pass", apiKey.trim())
                        .queryParam("msg", encodedMsg)
                        .build(true))
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    int code = response.getStatusCode().value();
                    throw new FreeMobileApiException(code, "Erreur API Free Mobile (HTTP " + code + ")");
                })
                .toBodilessEntity();
    }

    private void executeDiscordSend(String webhookUrl, String rawMessage) {
        if (isFakeDiscordUrl(webhookUrl)) {
            log.info("[SIMULATION DISCORD] Message envoyé : {}", rawMessage);
            return;
        }

        try {
            Map<String, String> payload = Map.of("content", rawMessage);

            genericRestClient.post()
                    .uri(webhookUrl.trim())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();

            log.info("Notification envoyée avec succès sur Discord.");
        } catch (Exception e) {
            throw new FreeMobileApiException(400, "URL Webhook Discord invalide ou inaccessible.");
        }
    }

    private boolean isFakeFreeMobile(String user, String apiKey) {
        return user != null && apiKey != null
                && "00000000".equals(user.trim())
                && "TEST_KEY".equals(apiKey.trim());
    }

    private boolean isFakeDiscordUrl(String url) {
        if (url == null) return false;
        String cleanUrl = url.trim();
        return cleanUrl.equals("https://discord.com")
                || cleanUrl.equals("https://discord.com");
    }
}
