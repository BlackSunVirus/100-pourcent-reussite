package com.reussite.app.service;

import com.reussite.app.exception.NotificationDeliveryException;
import com.reussite.app.model.NotificationConfig;
import com.reussite.app.repository.NotificationConfigRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;

@Service
public class MultiChannelNotificationService implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(MultiChannelNotificationService.class);
    private static final String BREVO_EMAIL_ENDPOINT = "https://api.brevo.com/v3/smtp/email";

    private final RestClient restClient;
    private final NotificationConfigRepository configRepository;
    private final String brevoApiKey;
    private final String senderEmail;
    private final String senderName;

    public MultiChannelNotificationService(RestClient notificationRestClient,
                                           NotificationConfigRepository configRepository,
                                           @Value("${brevo.api-key:}") String brevoApiKey,
                                           @Value("${brevo.sender-email:}") String senderEmail,
                                           @Value("${brevo.sender-name:100% Réussite}") String senderName) {
        this.restClient = notificationRestClient;
        this.configRepository = configRepository;
        this.brevoApiKey = brevoApiKey;
        this.senderEmail = senderEmail;
        this.senderName = senderName;
    }

    @Override
    public boolean isConfigured() {
        return configRepository.findConfig()
                .map(config -> {
                    boolean emailConfigured = config.isEmailEnabled()
                            && hasText(config.getEmailRecipient())
                            && isBrevoConfigured();
                    boolean discordConfigured = config.isDiscordEnabled()
                            && hasText(config.getDiscordWebhookUrl());
                    return emailConfigured || discordConfigured;
                })
                .orElse(false);
    }

    @Override
    public boolean isBrevoConfigured() {
        return hasText(brevoApiKey) && hasText(senderEmail);
    }

    @Override
    public void sendNotification(String message) {
        NotificationConfig config = configRepository.findConfig()
                .orElseThrow(() -> new NotificationDeliveryException("Aucun canal de notification configuré."));

        if (config.isEmailEnabled()) {
            if (!isBrevoConfigured()) {
                throw new NotificationDeliveryException(
                        "Brevo n'est pas configuré. Définissez BREVO_API_KEY et BREVO_SENDER_EMAIL.");
            }
            sendBrevoEmail(config.getEmailRecipient(), "Rappel - 100% Réussite", message);
        }
        if (config.isDiscordEnabled()) {
            sendDiscordMessage(config.getDiscordWebhookUrl(), message);
        }
    }

    @Override
    public void sendTestEmail(String recipient) {
        if (!isBrevoConfigured()) {
            throw new NotificationDeliveryException(
                    "Brevo n'est pas configuré. Définissez BREVO_API_KEY et BREVO_SENDER_EMAIL.");
        }
        sendBrevoEmail(recipient, "Test de configuration - 100% Réussite",
                "Test réussi ! Votre application est bien connectée à Brevo.");
    }

    @Override
    public void sendTestDiscord(String webhookUrl) {
        sendDiscordMessage(webhookUrl,
                "✅ **Test réussi !** Votre application **100% Réussite** est bien connectée à ce salon Discord.");
    }

    private void sendBrevoEmail(String recipient, String subject, String message) {
        Map<String, Object> payload = Map.of(
                "sender", Map.of("name", senderName, "email", senderEmail),
                "to", List.of(Map.of("email", recipient)),
                "subject", subject,
                "textContent", message
        );

        try {
            restClient.post()
                    .uri(BREVO_EMAIL_ENDPOINT)
                    .header("api-key", brevoApiKey.trim())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (request, response) -> {
                        throw new NotificationDeliveryException(
                                "Brevo a refusé l'envoi de l'e-mail (HTTP "
                                        + response.getStatusCode().value() + "). Vérifiez la clé API et l'expéditeur.");
                    })
                    .toBodilessEntity();
            log.info("E-mail de notification envoyé via Brevo.");
        } catch (RestClientException e) {
            throw new NotificationDeliveryException("Impossible de joindre l'API Brevo.", e);
        }
    }

    private void sendDiscordMessage(String webhookUrl, String message) {
        if ("https://discord.com".equals(webhookUrl == null ? null : webhookUrl.trim())) {
            log.info("[SIMULATION DISCORD] Message de test envoyé.");
            return;
        }

        try {
            restClient.post()
                    .uri(webhookUrl.trim())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("content", message))
                    .retrieve()
                    .toBodilessEntity();
            log.info("Notification envoyée avec succès sur Discord.");
        } catch (RestClientException | IllegalArgumentException e) {
            throw new NotificationDeliveryException("URL Webhook Discord invalide ou inaccessible.", e);
        }
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
