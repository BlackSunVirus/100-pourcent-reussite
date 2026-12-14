package com.reussite.app.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public class NotificationConfigDto {

    private boolean emailEnabled;

    @Email(message = "Saisissez une adresse e-mail valide.")
    @Size(max = 254, message = "L'adresse e-mail ne peut pas dépasser 254 caractères.")
    private String emailRecipient;

    private boolean discordEnabled = false;
    private String discordWebhookUrl;

    private boolean autoStartWindows = true;

    public boolean isEmailEnabled() { return emailEnabled; }
    public void setEmailEnabled(boolean emailEnabled) { this.emailEnabled = emailEnabled; }
    public String getEmailRecipient() { return emailRecipient; }
    public void setEmailRecipient(String emailRecipient) { this.emailRecipient = emailRecipient; }
    public boolean isDiscordEnabled() { return discordEnabled; }
    public void setDiscordEnabled(boolean discordEnabled) { this.discordEnabled = discordEnabled; }
    public String getDiscordWebhookUrl() { return discordWebhookUrl; }
    public void setDiscordWebhookUrl(String discordWebhookUrl) { this.discordWebhookUrl = discordWebhookUrl; }
    public boolean isAutoStartWindows() { return autoStartWindows; }
    public void setAutoStartWindows(boolean autoStartWindows) { this.autoStartWindows = autoStartWindows; }
}
