package com.reussite.app.model;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "notification_config")
public class NotificationConfig {

    // Singleton en base : on utilise toujours l'ID 1L
    @Id
    private Long id = 1L;

    @Column(nullable = false)
    private String freeUser;

    @Column(nullable = false)
    private String freeApiKey;

    private boolean autoStartEnabled;

    public NotificationConfig() {
    }

    public NotificationConfig(String freeUser, String freeApiKey, boolean autoStartEnabled) {
        this.id = 1L;
        this.freeUser = freeUser;
        this.freeApiKey = freeApiKey;
        this.autoStartEnabled = autoStartEnabled;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public boolean isAutoStartEnabled() {
        return autoStartEnabled;
    }

    public void setAutoStartEnabled(boolean autoStartEnabled) {
        this.autoStartEnabled = autoStartEnabled;
    }
}