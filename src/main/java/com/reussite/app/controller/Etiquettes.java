package com.reussite.app.controller;

import java.util.Map;

import org.springframework.stereotype.Component;
import com.reussite.app.model.Question;

/**
 * Affichage seulement (rien en base) : petite étiquette colorée devant chaque question,
 * comme sur la maquette. Utilisé dans le template : ${@etiquettes.texte(q)}.
 */
@Component("etiquettes")
public class Etiquettes {

    private record Etiquette(String texte, String couleur) {
    }

    /**
     * Questions prédéfinies → étiquette de la maquette.
     */
    private static final Map<String, Etiquette> PREDEFINIES = Map.of(
            "Qu’est-ce que tu as fait aujourd’hui ?", new Etiquette("Ma journée", "indigo"),
            "Qu’est-ce que tu as réussi ?", new Etiquette("Réussites", "vert"),
            "Qu’est-ce que tu as trouvé dur ?", new Etiquette("Difficultés", "orange"));

    public String texte(Question q) {
        return etiquette(q).texte();
    }

    public String couleur(Question q) {
        return etiquette(q).couleur();
    }

    private Etiquette etiquette(Question q) {
        Etiquette e = PREDEFINIES.get(q.getLibelle());
        if (e != null) return e;
        return switch (q.getType()) {
            case TACHES -> new Etiquette("À réviser", "violet");
            case ECHELLE -> new Etiquette("Confiance", "bleu");
            case DUREE -> new Etiquette("Temps", "gris");
            default -> new Etiquette("Question", "gris");
        };
    }

}
