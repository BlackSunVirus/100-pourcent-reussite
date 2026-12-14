package com.reussite.app.dto;

public class NotificationConfigDto {

    private boolean freeMobileEnabled = true;
    private String freeUser;
    private String freeApiKey;

    private boolean discordEnabled = false;
    private String discordWebhookUrl;

    private boolean autoStartWindows = true;

    // Getters et Setters
    public boolean isFreeMobileEnabled() { return freeMobileEnabled; }
    public void setFreeMobileEnabled(boolean freeMobileEnabled) { this.freeMobileEnabled = freeMobileEnabled; }
    public String getFreeUser() { return freeUser; }
    public void setFreeUser(String freeUser) { this.freeUser = freeUser; }
    public String getFreeApiKey() { return freeApiKey; }
    public void setFreeApiKey(String freeApiKey) { this.freeApiKey = freeApiKey; }
    public boolean isDiscordEnabled() { return discordEnabled; }
    public void setDiscordEnabled(boolean discordEnabled) { this.discordEnabled = discordEnabled; }
    public String getDiscordWebhookUrl() { return discordWebhookUrl; }
    public void setDiscordWebhookUrl(String discordWebhookUrl) { this.discordWebhookUrl = discordWebhookUrl; }
    public boolean isAutoStartWindows() { return autoStartWindows; }
    public void setAutoStartWindows(boolean autoStartWindows) { this.autoStartWindows = autoStartWindows; }
}
