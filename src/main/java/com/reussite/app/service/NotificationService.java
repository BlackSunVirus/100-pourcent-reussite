package com.reussite.app.service;

/** Interface de notification commune aux modules métier de l'application. */
public interface NotificationService {

    /** Envoie le message sur les canaux activés dans la configuration. */
    void sendNotification(String message);

    /** Teste l'envoi d'un e-mail au destinataire fourni. */
    void sendTestEmail(String recipient);

    boolean isConfigured();

    /** Indique si la clé Brevo et l'adresse expéditeur sont définies. */
    boolean isBrevoConfigured();

    void sendTestDiscord(String webhookUrl);
}