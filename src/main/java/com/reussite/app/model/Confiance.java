package com.reussite.app.model;

/**
 * Libelles et couleurs de l'echelle 1 a 5 (questions de type ECHELLE).
 * Le "code" sert de classe CSS pour la couleur de la pastille.
 */
public enum Confiance {
    PERDU(1, "Perdu", "perdu"),
    FRAGILE(2, "Fragile", "fragile"),
    MOYEN(3, "Moyen", "moyen"),
    A_L_AISE(4, "À l’aise", "aise"),
    MAITRISE(5, "Maîtrisé", "maitrise");

    private final int niveau;
    private final String libelle;
    private final String code;

    Confiance(int niveau, String libelle, String code) {
        this.niveau = niveau;
        this.libelle = libelle;
        this.code = code;
    }

    /** Confiance correspondant a un niveau 1..5, ou null. */
    public static Confiance depuisNiveau(Integer niveau) {
        if (niveau == null) return null;
        for (Confiance c : values()) {
            if (c.niveau == niveau) return c;
        }
        return null;
    }

    public int getNiveau() { return niveau; }
    public String getLibelle() { return libelle; }
    public String getCode() { return code; }
}
