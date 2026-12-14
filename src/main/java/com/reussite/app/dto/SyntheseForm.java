package com.reussite.app.dto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Donnees saisies dans le formulaire "Bilan du soir" (la synthese).
 * Le formulaire est genere a partir des questions actives : chaque champ s'appelle
 * reponses[idQuestion]. Les taches a reviser arrivent dans "taches" (un champ cache par tache).
 */
public class SyntheseForm {

    /** idQuestion -> contenu saisi (texte, niveau 1..5 ou nombre de minutes). */
    private Map<Long, String> reponses = new HashMap<>();

    /** Libelles des taches a reviser (question de type TACHES). */
    private List<String> taches = new ArrayList<>();

    public Map<Long, String> getReponses() { return reponses; }
    public void setReponses(Map<Long, String> reponses) { this.reponses = reponses == null ? new HashMap<>() : reponses; }
    public List<String> getTaches() { return taches; }
    public void setTaches(List<String> taches) { this.taches = taches == null ? new ArrayList<>() : taches; }
}
