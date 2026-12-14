package com.reussite.app.service;

/**
 * Interface exposée aux autres modules métier de l'application.
 * Permet d'envoyer une notification SMS sans connaître les détails de l'API Free Mobile.
 */
public interface NotificationService {

    /**
     * Envoie un SMS avec les identifiants enregistrés en base de données.
     *
     * @param message Texte du SMS (encodé automatiquement en UTF-8).
     */
    void sendNotification(String message);

    /**
     * Teste l'envoi d'un SMS avec des identifiants temporaires avant sauvegarde.
     */
    void sendTestSms(String user, String apiKey);

    /**
     * Vérifie si la configuration SMS est présente en base.
     */
    boolean isConfigured();

    void sendTestDiscord(String webhookUrl);
}