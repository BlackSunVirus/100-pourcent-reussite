package com.reussite.app.service;

import java.time.LocalDate;
import java.util.List;

import com.reussite.app.model.Confiance;
import com.reussite.app.model.Tache;

/**
 * Une colonne du bloc "Ma semaine".
 *
 * @param confiance confiance du bilan de ce jour, ou null s'il n'y a pas de bilan
 */
public record JourSemaine(LocalDate date, String libelle, List<Tache> faites, List<Tache> ajoutees,
                          Confiance confiance, boolean aujourdhui, boolean aVenir) {

    public boolean isVide() {
        return faites.isEmpty() && ajoutees.isEmpty();
    }
}
