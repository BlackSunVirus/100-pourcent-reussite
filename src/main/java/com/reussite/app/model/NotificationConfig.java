package com.reussite.app.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class NotificationConfig {

    private boolean emailEnabled;
    private String emailRecipient;

    private boolean discordEnabled;
    private String discordWebhookUrl;

    private boolean autoStartEnabled;

    public NotificationConfig() {
    }

    public boolean isAtLeastOneChannelConfigured() {
        boolean emailOk = emailEnabled && emailRecipient != null && !emailRecipient.isBlank();
        boolean discordOk = discordEnabled && discordWebhookUrl != null && !discordWebhookUrl.isBlank();
        return emailOk || discordOk;
    }

    public boolean isEmailEnabled() { return emailEnabled; }
    public void setEmailEnabled(boolean emailEnabled) { this.emailEnabled = emailEnabled; }
    public String getEmailRecipient() { return emailRecipient; }
    public void setEmailRecipient(String emailRecipient) { this.emailRecipient = emailRecipient; }
    public boolean isDiscordEnabled() { return discordEnabled; }
    public void setDiscordEnabled(boolean discordEnabled) { this.discordEnabled = discordEnabled; }
    public String getDiscordWebhookUrl() { return discordWebhookUrl; }
    public void setDiscordWebhookUrl(String discordWebhookUrl) { this.discordWebhookUrl = discordWebhookUrl; }
    public boolean isAutoStartEnabled() { return autoStartEnabled; }
    public void setAutoStartEnabled(boolean autoStartEnabled) { this.autoStartEnabled = autoStartEnabled; }
}
