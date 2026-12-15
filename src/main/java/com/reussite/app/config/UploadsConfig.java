package com.reussite.app.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

/** Sert les photos et pièces jointes enregistrées : /uploads/<nom> → dossier app.uploads.dossier. */
@Configuration
public class UploadsConfig implements WebMvcConfigurer {

    private final String dossier;

    public UploadsConfig(@Value("${app.uploads.dossier:uploads}") String dossier) {
        this.dossier = dossier;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String chemin = Paths.get(dossier).toAbsolutePath().normalize().toUri().toString();
        registry.addResourceHandler("/uploads/**").addResourceLocations(chemin);
    }
}
