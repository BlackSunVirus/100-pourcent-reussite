package com.reussite.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class FreeMobileConfigDto {

    @NotBlank(message = "L'identifiant Free Mobile est obligatoire.")
    @Pattern(regexp = "\\d{8}", message = "L'identifiant Free Mobile doit contenir exactement 8 chiffres.")
    private String freeUser;

    @NotBlank(message = "La clé d'identification API SMS est obligatoire.")
    private String freeApiKey;

    private boolean autoStartWindows = true;

    public String getFreeUser() { return freeUser; }
    public void setFreeUser(String freeUser) { this.freeUser = freeUser; }
    public String getFreeApiKey() { return freeApiKey; }
    public void setFreeApiKey(String freeApiKey) { this.freeApiKey = freeApiKey; }
    public boolean isAutoStartWindows() { return autoStartWindows; }
    public void setAutoStartWindows(boolean autoStartWindows) { this.autoStartWindows = autoStartWindows; }
}
