package com.reussite.app.dto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Données saisies dans le formulaire "Bilan du soir" (la synthese).
 * Le formulaire est généré à partir des questions actives : chaque champ s'appelle
 * reponses[idQuestion]. Les tâches à reviser arrivent dans "taches" (un champ caché par tâche).
 */
public class SyntheseForm {

    /**
     * idQuestion → contenu saisi (texte, niveau 1..5 ou nombre de minutes).
     */
    private Map<Long, String> reponses = new HashMap<>();

    /**
     * Libellés des tâches à réviser (question de type TACHES).
     */
    private List<String> taches = new ArrayList<>();

    public Map<Long, String> getReponses() {
        return reponses;
    }

    public void setReponses(Map<Long, String> reponses) {
        this.reponses = reponses == null ? new HashMap<>() : reponses;
    }

    public List<String> getTaches() {
        return taches;
    }

    public void setTaches(List<String> taches) {
        this.taches = taches == null ? new ArrayList<>() : taches;
    }
}
