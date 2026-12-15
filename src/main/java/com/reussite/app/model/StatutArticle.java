package com.reussite.app.model;

public enum StatutArticle {
    BROUILLON("Brouillon"),
    PUBLIE("Publié");

    private final String libelle;

    StatutArticle(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}