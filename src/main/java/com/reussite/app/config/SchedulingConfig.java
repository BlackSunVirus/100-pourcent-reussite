package com.reussite.app.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Active les taches planifiees (rappel du soir) quelle que soit la classe lancee :
 * Application (depuis l'IDE) ou DesktopApplication (le jar).
 * Avant, @EnableScheduling n'etait que sur DesktopApplication : en lancant Application, aucun rappel ne partait.
 */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
