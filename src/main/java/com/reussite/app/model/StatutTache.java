package com.reussite.app.model;

/** Regle 5 : statut d'une tache. */
public enum StatutTache {
    A_FAIRE("À faire"),
    EN_COURS("En cours"),
    REALISEE("Réalisée"),
    ABANDONNEE("Abandonnée");

    private final String libelle;

    StatutTache(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() { return libelle; }

    /** Tache encore a traiter (affichee dans "Mes taches a reviser"). */
    public boolean isOuverte() {
        return this == A_FAIRE || this == EN_COURS;
    }
}
