package com.reussite.app.service;
https://github.com/BlackSunVirus/100-pourcent-reussite/pull/4/conflict?name=src%252Fmain%252Fjava%252Fcom%252Freussite%252Fapp%252Fservice%252FNotificationService.java&ancestor_oid=1f515a9f23f11ba3771525b774900a99eddb2761&base_oid=7d439f0001c24b9d5a2f8666d09eb2fb8e1ff831&head_oid=1152961d3083ca12ec079b6bd8a3de749add066c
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