package com.reussite.app.model;

public class NotificationConfig {

    private boolean freeMobileEnabled;
    private String freeUser;
    private String freeApiKey;

    private boolean discordEnabled;
    private String discordWebhookUrl;

    private boolean autoStartEnabled;

    public NotificationConfig() {
    }

    public boolean isAtLeastOneChannelConfigured() {
        boolean freeOk = freeMobileEnabled && freeUser != null && !freeUser.isBlank() && freeApiKey != null && !freeApiKey.isBlank();
        boolean discordOk = discordEnabled && discordWebhookUrl != null && !discordWebhookUrl.isBlank();
        return freeOk || discordOk;
    }

    // Getters et Setters identiques
    public boolean isFreeMobileEnabled() {
        return freeMobileEnabled;
    }

    public void setFreeMobileEnabled(boolean freeMobileEnabled) {
        this.freeMobileEnabled = freeMobileEnabled;
    }

    public String getFreeUser() {
        return freeUser;
    }

    public void setFreeUser(String freeUser) {
        this.freeUser = freeUser;
    }

    public String getFreeApiKey() {
        return freeApiKey;
    }

    public void setFreeApiKey(String freeApiKey) {
        this.freeApiKey = freeApiKey;
    }

    public boolean isDiscordEnabled() {
        return discordEnabled;
    }

    public void setDiscordEnabled(boolean discordEnabled) {
        this.discordEnabled = discordEnabled;
    }

    public String getDiscordWebhookUrl() {
        return discordWebhookUrl;
    }

    public void setDiscordWebhookUrl(String discordWebhookUrl) {
        this.discordWebhookUrl = discordWebhookUrl;
    }

    public boolean isAutoStartEnabled() {
        return autoStartEnabled;
    }

    public void setAutoStartEnabled(boolean autoStartEnabled) {
        this.autoStartEnabled = autoStartEnabled;
    }
}
