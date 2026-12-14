package com.reussite.app.model;

/**
 * Type de réponse attendue pour une question du bilan (colonne de droite dans Réglages > Questions du bilan).
 */
public enum TypeQuestion {
    TEXTE("Texte"),
    TACHES("Ajout de tâches"),
    ECHELLE("Échelle 1 à 5"),
    DUREE("Durée");

    private final String libelle;

    TypeQuestion(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
